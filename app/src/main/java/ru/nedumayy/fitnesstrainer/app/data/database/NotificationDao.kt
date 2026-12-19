package ru.nedumayy.fitnesstrainer.app.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import ru.nedumayy.fitnesstrainer.app.data.database.model.NotificationDashboardDbModel

/**
 * Интерфейс для работы с базой данных
 */
@Dao
interface NotificationDao {

    @Query("SELECT * FROM notification_dashboard WHERE idUser =:idUser")
    suspend fun getNotificationList(idUser: String): List<NotificationDashboardDbModel>

    @Query("SELECT * FROM notification_dashboard WHERE id=:id AND idUser=:idUser")
    suspend fun getNotificationItem(id: Int, idUser: String): NotificationDashboardDbModel?

    @Query("SELECT * FROM notification_dashboard")
    suspend fun getAllNotificationItems(): List<NotificationDashboardDbModel>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addNotificationItem(notificationItem: NotificationDashboardDbModel): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addNotificationItems(notificationItems: List<NotificationDashboardDbModel>)

    @Update(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateNotificationItem(notificationItem: NotificationDashboardDbModel)

    @Query("DELETE FROM notification_dashboard WHERE id =:id")
    suspend fun deleteNotificationItem(id: Int)

    @Query("SELECT * FROM notification_dashboard WHERE id=:id")
    suspend fun getNotificationItem(id: Int): NotificationDashboardDbModel

    @Query("SELECT * FROM notification_dashboard WHERE name=:name")
    suspend fun getNotificationItem(name: String): NotificationDashboardDbModel

    @Query("DELETE FROM notification_dashboard")
    suspend fun clearDataBase()

}
