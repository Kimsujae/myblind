package com.example.myblind.data.repository

import android.util.Log
import com.example.myblind.data.model.ContentMapper.toContent
import com.example.myblind.data.model.ContentMapper.toEntity
import com.example.myblind.data.model.ContentMapper.toRequest
import com.example.myblind.data.source.local.dao.ContentDao
import com.example.myblind.data.source.remote.api.ContentService
import com.example.myblind.domain.model.Content
import com.example.myblind.domain.repository.ContentRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.io.IOException
import javax.inject.Inject
import kotlin.collections.emptyList

class ContentRepositoryImpl @Inject constructor(
    private val contentService: ContentService,
    private val contentDao: ContentDao
) : ContentRepository {
    override fun loadList(): Flow<List<Content>> {
        return flow {
//            contentDao.selectAll().collect{list->
//                emit(list.map { it.toContent() })
//
//            }
            emit(
                try {
                    contentService.getList().data.map { it.toContent() }

                } catch (e: IOException) {
                    emptyList()

                })
            Log.d("받아온데이터", contentService.getList().data.toString())

        }
    }

    override suspend fun save(item: Content): Boolean {
        return try {
            contentService.saveItem(item.toRequest())
            contentDao.insert(item.toEntity())
            true
        } catch (e: IOException) {
            false
        }
    }

    override suspend fun update(item: Content): Boolean {
        return try {
            contentService.updateItem(item.toRequest())
            contentDao.insert(item.toEntity())
            true
        } catch (e: IOException) {
            false
        }
    }

    override suspend fun delete(item: Content): Boolean {
        return try {
            item.id?.let { contentService.deleteItem(it) }
            true
        }catch (e:IOException){
            false
        }
    }
}