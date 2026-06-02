package com.pucetec.ae1473exam1.services

import com.pucetec.ae1473exam1.dto.BookRequest
import com.pucetec.ae1473exam1.dto.BookResponse
import com.pucetec.ae1473exam1.entities.Book
import com.pucetec.ae1473exam1.repositories.BookRepository
import org.springframework.stereotype.Service

@Service
class BookService(
    private val repository: BookRepository
) {

    private fun capitalizeWords(text: String): String {
        return text
            .trim()
            .split(" ")
            .filter { it.isNotBlank() }
            .joinToString(" ") {
                it.lowercase()
                    .replaceFirstChar { letter -> letter.uppercase() }
            }
    }

    private fun generateSlug(title: String): String {
        return title.lowercase().replace(" ", "-")
    }

    private fun calculateFinalPrice(priceUsd: Double): Double {
        return priceUsd * 1.12
    }

    fun createBook(request: BookRequest): BookResponse {

        val normalizedTitle = capitalizeWords(request.title)

        val normalizedAuthor = capitalizeWords(request.author)

        val book = Book(
            title = normalizedTitle,
            author = normalizedAuthor,
            priceUsd = request.priceUsd
        )

        val savedBook = repository.save(book)

        return BookResponse(
            id = savedBook.id,
            title = savedBook.title,
            author = savedBook.author,
            slug = generateSlug(savedBook.title),
            priceUsd = savedBook.priceUsd,
            finalPrice = calculateFinalPrice(savedBook.priceUsd)
        )
    }

    fun getAllBooks(): List<BookResponse> {

        return repository.findAll()
            .map { book ->
                BookResponse(
                    id = book.id,
                    title = book.title,
                    author = book.author,
                    slug = generateSlug(book.title),
                    priceUsd = book.priceUsd,
                    finalPrice = calculateFinalPrice(book.priceUsd)
                )
            }
            .sortedBy { it.title }
    }
}