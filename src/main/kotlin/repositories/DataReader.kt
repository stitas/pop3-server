package repositories

class DataReader(val dataFilename: String) {
    fun readAllLines(): List<String> {
        val inputStream = Thread.currentThread()
            .contextClassLoader
            .getResourceAsStream(dataFilename)
            ?: error("Failed to open $dataFilename")

        return inputStream.bufferedReader().use { it.readLines() }
    }
}