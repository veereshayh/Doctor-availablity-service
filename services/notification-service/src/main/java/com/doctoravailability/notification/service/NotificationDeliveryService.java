package com.doctoravailability.notification.service;

import com.doctoravailability.notification.model.NotificationLog;

public interface NotificationDeliveryService {

	NotificationLog deliver(NotificationLog notificationLog);
}
