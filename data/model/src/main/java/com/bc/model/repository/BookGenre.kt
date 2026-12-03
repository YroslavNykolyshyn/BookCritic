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

    val BookGenre.searchTerm: String
        get() = id.replace('_', ' ')
}