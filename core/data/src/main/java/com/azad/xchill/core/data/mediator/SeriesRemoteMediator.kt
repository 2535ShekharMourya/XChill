package com.azad.xchill.core.data.mediator

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import androidx.room.withTransaction
import com.azad.xchill.core.database.NanoPlayDatabase
import com.azad.xchill.core.database.entity.SeriesEntity
import com.azad.xchill.core.database.entity.toEntity
import com.azad.xchill.core.network.db.RemoteDataSource
import java.io.IOException

@OptIn(ExperimentalPagingApi::class)
class SeriesRemoteMediator(
    private val database: NanoPlayDatabase,
    private val remoteDataSource: RemoteDataSource
) : RemoteMediator<Int, SeriesEntity>() {

    override suspend fun load(
        loadType: LoadType,
        state: PagingState<Int, SeriesEntity>
    ): MediatorResult {
        return try {
            if (loadType == LoadType.PREPEND) {
                return MediatorResult.Success(endOfPaginationReached = true)
            }

            // Fetch from Firebase
            val remoteSeries = remoteDataSource.fetchSeriesList()

            // Save to Room cache
            database.withTransaction {
                if (loadType == LoadType.REFRESH) {
                    database.seriesDao().clearAllSeries()
                }
                database.seriesDao().insertSeries(remoteSeries.map { it.toEntity() })
            }

            MediatorResult.Success(endOfPaginationReached = true)
        } catch (e: IOException) {
            MediatorResult.Error(e)
        } catch (e: Exception) {
            MediatorResult.Error(e)
        }
    }
}
