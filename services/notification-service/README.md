# Notification Service

Target port: `8085`

Database: `dhub_notification`

Owns:

- Patient care update subscriptions
- Notification inbox
- Unread/read status
- In-app delivery audit
- Email, SMS, and push delivery hooks

Move from monolith:

- `PatientSubscriptionController`
- `NotificationController`
- `PatientSubscriptionService`, `NotificationService`
- `PatientSubscription`, `NotificationLog`
- subscription and notification repositories/DTOs

Consumes:

- `DoctorAvailabilityUpdated` event from Availability Service
- Patient and doctor IDs from Auth/Patient/Doctor services

Delivery modes:

- In-app notifications are enabled by default and stored in `notification_log`.
- Email/SMS/push are disabled by default for local development.
- Set `NOTIFICATION_EMAIL_ENABLED=true`, `NOTIFICATION_SMS_ENABLED=true`, or `NOTIFICATION_PUSH_ENABLED=true` to enable external delivery.
- Provider value `log` records what would be sent without calling a vendor.
- Provider value `webhook` posts a JSON payload to the matching webhook URL, for example `NOTIFICATION_SMS_WEBHOOK_URL`.

Example webhook payload:

```json
{
  "channel": "SMS",
  "recipient": "9999999999",
  "subject": "Doctor availability update",
  "message": "Rajeev updated availability for 2026-06-01: available",
  "patientId": 11,
  "doctorId": 7,
  "doctorName": "Rajeev",
  "availableDate": "2026-06-01"
}
```
