package com.bc.model.repository

data class BookGenre(
    val id: String,
    val name: String,
    val isCustom: Boolean = false,
)

object BookGenres {
    const val FICTION = "fiction"
    const val FANTASY = "fantasy"
    const val SCIENCE_FICTION = "science_fiction"
    const val MYSTERY = "mystery"
    const val THRILLER = "thriller"
    const val ROMANCE = "romance"
    const val HORROR = "horror"
    const val HISTORY = "history"
    const val BIOGRAPHY = "biography"
    const val SELF_HELP = "self"

    // ... rest

    // Order here = order in the dropdown
    val predefined = listOf(
        BookGenre(FICTION, "Fiction"),
        BookGenre(FANTASY, "Fantasy"),
        BookGenre(SCIENCE_FICTION, "Science Fiction"),
        BookGenre(MYSTERY, "Mystery"),
        BookGenre(THRILLER, "Thriller"),
        BookGenre(ROMANCE, "Romance"),
        BookGenre(HORROR, "Horror"),
        BookGenre(HISTORY, "History"),
        BookGenre(BIOGRAPHY, "Biography"),
        BookGenre(SELF_HELP, "Self Help"),

        // Other genres
    )

    val ordered = listOf(
        FICTION, FANTASY, SCIENCE_FICTION,
    )
}

fun String.toBookGenre(): BookGenre? {
    val s = lowercase()

    val id = when {
        "science fiction" in s || "sci-fi" in s ->
            BookGenres.SCIENCE_FICTION
        "fantasy" in s -> BookGenres.FANTASY
        "mystery" in s || "detective" in s || "crime" in s ->
            BookGenres.MYSTERY
        "thriller" in s || "suspense" in s ->
            BookGenres.THRILLER
        "romance" in s -> BookGenres.ROMANCE
        "horror" in s -> BookGenres.HORROR
        "history" in s || "historical" in s ->
            BookGenres.HISTORY
        "biography" in s || "memoir" in s ->
            BookGenres.BIOGRAPHY
        "self-help" in s || "self help" in s ->
            BookGenres.SELF_HELP
        "fiction" in s -> BookGenres.FICTION
        else -> return null
    }

    return BookGenres.predefined.firstOrNull { it.id == id }
}

fun List<String>.toBookGenre(): BookGenre? = firstNotNullOfOrNull { it.toBookGenre() }