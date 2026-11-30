package iterators

class RepeatingListIterator<out T>(private val source: List<T>) : ListIterator<T> {
	// index of the element returned by the next call to next()
	var index = 0

	override fun hasNext(): Boolean =
			source.isNotEmpty()


	override fun next(): T {
		if (source.isEmpty()) throw NoSuchElementException()
		val result = source[index]
		index = if (index == source.lastIndex) 0 else index + 1
		return result
	}

	/**
	 * Returns `true` if there are elements in the iteration before the current element.
	 */
	override fun hasPrevious(): Boolean =
			source.isNotEmpty()

	/**
	 * Returns the index of the element that would be returned by a subsequent call to [next].
	 */
	override fun nextIndex(): Int = index

	/**
	 * Returns the previous element in the iteration and moves the cursor position backwards.
	 */
	override fun previous(): T {
		if (source.isEmpty()) throw NoSuchElementException()
		index = previousIndex()
		return source[index]
	}

	/**
	 * Returns the index of the element that would be returned by a subsequent call to [previous].
	 */
	override fun previousIndex(): Int = if (index == 0)
		source.size - 1
	else
		index - 1
}

fun <T> List<T>.repeatingListIterator() = RepeatingListIterator(this)