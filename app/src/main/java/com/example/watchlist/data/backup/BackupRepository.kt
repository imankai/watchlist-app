package com.example.watchlist.data.backup

import android.content.ContentResolver
import android.net.Uri
import com.example.watchlist.data.local.LocalMovieRepository
import com.google.gson.GsonBuilder
import com.google.gson.JsonParseException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class BackupRepository(private val local: LocalMovieRepository) {
    private val gson = GsonBuilder().setPrettyPrinting().create()

    /** Записывает все сохранённые фильмы в выбранный файл. Возвращает количество записанных фильмов. */
    suspend fun exportTo(resolver: ContentResolver, uri: Uri): Int =
        withContext(Dispatchers.IO) {
            val movies = local.getAllSaved()
            require(movies.isNotEmpty()) { "No saved movies to export" }
            val json = gson.toJson(BackupFile(movies = movies.map { it.toBackup() }))
            val stream = resolver.openOutputStream(uri)
                ?: error("Cannot open the file for writing")
            stream.bufferedWriter().use { it.write(json) }
            movies.size
        }

    /** Читает фильмы из выбранного файла и сохраняет их в Room. Возвращает количество сохранённых фильмов. */
    suspend fun importFrom(resolver: ContentResolver, uri: Uri): Int =
        withContext(Dispatchers.IO) {
            val stream = resolver.openInputStream(uri)
                ?: error("Cannot open the file for reading")
            val text = stream.bufferedReader().use { it.readText() }
            val backup = try {
                gson.fromJson(text, BackupFile::class.java)
            } catch (e: JsonParseException) {
                null
            }
            val items = backup?.movies
                ?: throw IllegalArgumentException("This is not a Watchlist backup file")
            val validMovies = items.mapNotNull { it.toMovieOrNull() }
            require(validMovies.isNotEmpty()) { "Backup file contains no valid movies" }
            local.importMovies(validMovies)
        }
}