package com.kacper.portfele.domain.model

/** Wynik operacji, która może się nie udać: Loading, Success z danymi albo Error z przyczyną. */
sealed interface LoadResult<out T> {
    data object Loading : LoadResult<Nothing>
    data class Success<out T>(val data: T) : LoadResult<T>
    data class Error(val error: AppError) : LoadResult<Nothing>
}

inline fun <T, R> LoadResult<T>.map(transform: (T) -> R): LoadResult<R> = when (this) {
    LoadResult.Loading -> LoadResult.Loading
    is LoadResult.Success -> LoadResult.Success(transform(data))
    is LoadResult.Error -> this
}

fun <T> LoadResult<T>.getOrNull(): T? = (this as? LoadResult.Success)?.data

val LoadResult<*>.isLoading: Boolean
    get() = this is LoadResult.Loading
