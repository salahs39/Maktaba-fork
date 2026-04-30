package com.ElOuedUniv.maktaba.data.repository

import com.ElOuedUniv.maktaba.data.model.Book
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.onStart
import javax.inject.Inject

class SupabaseBookRepositoryImpl @Inject constructor(
    private val supabaseClient: SupabaseClient
) : BookRepository {

    private val refreshSignal = MutableSharedFlow<Unit>(replay = 1)

    override fun getAllBooks(): Flow<List<Book>> = flow {
        refreshSignal.onStart { emit(Unit) }.collect {
            val books = supabaseClient.postgrest["books"].select().decodeList<Book>()
            emit(books)
        }
    }

    override suspend fun getBookByIsbn(isbn: String): Book? {
        return supabaseClient.postgrest["books"]
            .select {
                filter {
                    eq("isbn", isbn)
                }
            }
            .decodeSingleOrNull<Book>()
    }

    override suspend fun addBook(book: Book, imageBytes: ByteArray?) {
        var finalBook = book
        
        if (imageBytes != null) {
            val fileName = "${book.isbn}.jpg"
            val bucket = supabaseClient.storage["book_covers"]
            
            // Upload image
            bucket.upload(fileName, imageBytes) {
                upsert = true
            }
            
            // Get public URL
            val publicUrl = bucket.publicUrl(fileName)
            finalBook = book.copy(imageUrl = publicUrl)
        }

        supabaseClient.postgrest["books"].insert(finalBook)
        refreshSignal.emit(Unit) // Trigger refresh for all collectors
    }
}
