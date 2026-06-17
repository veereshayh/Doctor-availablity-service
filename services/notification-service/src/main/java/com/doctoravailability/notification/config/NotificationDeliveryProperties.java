package com.doctoravailability.notification.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "notification.delivery")
public class NotificationDeliveryProperties {

	private final Channel app = new Channel(true);
	private final Email email = new Email();
	private final ProviderChannel sms = new ProviderChannel(false);
	private final ProviderChannel push = new ProviderChannel(false);

	public Channel getApp() {
		return app;
	}

	public Email getEmail() {
		return email;
	}

	public ProviderChannel getSms() {
		return sms;
	}

	public ProviderChannel getPush() {
		return push;
	}

	public static class Channel {

		private boolean enabled;

		public Channel() {
		}

		public Channel(boolean enabled) {
			this.enabled = enabled;
		}

		public boolean isEnabled() {
			return enabled;
		}

		public void setEnabled(boolean enabled) {
			this.enabled = enabled;
		}
	}

	public static class Email extends Channel {

		private String from = "Doctor Availability Hub <no-reply@dhub.local>";
		private String provider = "log";
		private String webhookUrl;

		public String getFrom() {
			return from;
		}

		public void setFrom(String from) {
			this.from = from;
		}

		public String getProvider() {
			return provider;
		}

		public void setProvider(String provider) {
			this.provider = provider;
		}

		public String getWebhookUrl() {
			return webhookUrl;
		}

		public void setWebhookUrl(String webhookUrl) {
			this.webhookUrl = webhookUrl;
		}
	}

	public static class ProviderChannel extends Channel {

		private String provider = "log";
		private String webhookUrl;

		public ProviderChannel() {
		}

		public ProviderChannel(boolean enabled) {
			super(enabled);
		}

		public String getProvider() {
			return provider;
		}

		public void setProvider(String provider) {
			this.provider = provider;
		}

		public String getWebhookUrl() {
			return webhookUrl;
		}

		public void setWebhookUrl(String webhookUrl) {
			this.webhookUrl = webhookUrl;
		}
	}
}
