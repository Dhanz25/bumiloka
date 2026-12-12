package com.faiz.bumiloka.data.repository

import com.faiz.bumiloka.data.local.NotificationDao
import com.faiz.bumiloka.data.model.NotificationEntity
import kotlinx.coroutines.flow.Flow

class NotificationRepository(private val notificationDao: NotificationDao) {
    fun getAllNotifications(userId: String): Flow<List<NotificationEntity>> = notificationDao.getAllNotifications(userId)
    fun getUnreadCount(userId: String): Flow<Int> = notificationDao.getUnreadCount(userId)

    fun getNotificationsByCategory(userId: String, category: String): Flow<List<NotificationEntity>> = 
        notificationDao.getNotificationsByCategory(userId, category)

    suspend fun insert(notification: NotificationEntity) = notificationDao.insertNotification(notification)
    suspend fun markAsRead(id: Int) = notificationDao.markAsRead(id)
    suspend fun markAllAsRead(userId: String) = notificationDao.markAllAsRead(userId)
    suspend fun delete(notification: NotificationEntity) = notificationDao.deleteNotification(notification)
    suspend fun clearAll(userId: String) = notificationDao.deleteAllNotifications(userId)
}
