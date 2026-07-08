package com.xaesthetic.app.data.local.fake

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FakeLocalPhotoStoreTest {

    @Test
    fun save_and_getAll_filtersOutDeletedPhotos() = runBlocking {
        // Arrange
        val store = FakeLocalPhotoStore()
        val photo1 = FakeLocalPhotoStore.samplePhoto(id = "photo-1").copy(isDeleted = false)
        val photo2 = FakeLocalPhotoStore.samplePhoto(id = "photo-2").copy(isDeleted = true)

        // Act
        store.save(photo1)
        store.save(photo2)

        val activePhotos = store.getAll()
        val deletedPhotos = store.getDeleted()

        // Assert
        assertEquals(1, activePhotos.size)
        assertEquals("photo-1", activePhotos[0].id)

        assertEquals(1, deletedPhotos.size)
        assertEquals("photo-2", deletedPhotos[0].id)
    }

    @Test
    fun delete_marksPhotoAsDeleted() = runBlocking {
        // Arrange
        val store = FakeLocalPhotoStore()
        val photo = FakeLocalPhotoStore.samplePhoto(id = "photo-1").copy(isDeleted = false)
        store.save(photo)

        // Act
        store.delete("photo-1")

        val activePhotos = store.getAll()
        val deletedPhotos = store.getDeleted()

        // Assert
        assertTrue(activePhotos.isEmpty())
        assertEquals(1, deletedPhotos.size)
        assertEquals("photo-1", deletedPhotos[0].id)
    }

    @Test
    fun restore_unmarksPhotoAsDeleted() = runBlocking {
        // Arrange
        val store = FakeLocalPhotoStore()
        val photo = FakeLocalPhotoStore.samplePhoto(id = "photo-1").copy(isDeleted = true)
        store.save(photo)

        // Act
        store.restore("photo-1")

        val activePhotos = store.getAll()
        val deletedPhotos = store.getDeleted()

        // Assert
        assertEquals(1, activePhotos.size)
        assertEquals("photo-1", activePhotos[0].id)
        assertTrue(deletedPhotos.isEmpty())
    }

    @Test
    fun deletePermanently_removesPhotoCompletely() = runBlocking {
        // Arrange
        val store = FakeLocalPhotoStore()
        val photo = FakeLocalPhotoStore.samplePhoto(id = "photo-1").copy(isDeleted = true)
        store.save(photo)

        // Act
        store.deletePermanently("photo-1")

        val activePhotos = store.getAll()
        val deletedPhotos = store.getDeleted()

        // Assert
        assertTrue(activePhotos.isEmpty())
        assertTrue(deletedPhotos.isEmpty())
    }

    @Test
    fun save_importedPhoto_hasCorrectSource() = runBlocking {
        // Arrange
        val store = FakeLocalPhotoStore()
        val photo = FakeLocalPhotoStore.samplePhoto(id = "photo-import").copy(source = "import")

        // Act
        store.save(photo)
        val loaded = store.getAll().firstOrNull()

        // Assert
        assertEquals("import", loaded?.source)
    }
}
