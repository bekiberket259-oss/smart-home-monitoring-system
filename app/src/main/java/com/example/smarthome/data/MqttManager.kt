
package com.example.smarthome.data

import org.eclipse.paho.client.mqttv3.*

class MqttManager(
    private val onMessageReceived: (String) -> Unit,
    private val onConnectionChanged: (Boolean) -> Unit
) {

    private val brokerUrl = "tcp://broker.hivemq.com:1883"

    private val sensorTopic = "ktech/smartroom/demo2019/sensors"
    private val commandTopic = "ktech/smartroom/demo2019/commands"

    private val clientId =
        "SmartHomeAndroid-" + System.currentTimeMillis()

    private val client = MqttAsyncClient(
        brokerUrl,
        clientId,
        null
    )

    fun connect() {

        val options = MqttConnectOptions().apply {
            isAutomaticReconnect = true
            isCleanSession = true

            connectionTimeout = 15
            keepAliveInterval = 15
        }

        client.setCallback(object : MqttCallbackExtended {

            override fun connectionLost(cause: Throwable?) {
                onConnectionChanged(false)
            }

            override fun messageArrived(
                topic: String?,
                message: MqttMessage?
            ) {
                message?.let {
                    onMessageReceived(
                        String(it.payload, Charsets.UTF_8)
                    )
                }
            }

            override fun deliveryComplete(
                token: IMqttDeliveryToken?
            ) {
            }

            override fun connectComplete(
                reconnect: Boolean,
                serverURI: String?
            ) {
                onConnectionChanged(true)

                // Subscribe again after automatic reconnection.
                if (reconnect) {
                    subscribeToSensorTopic()
                }
            }
        })

        if (client.isConnected) return

        client.connect(
            options,
            null,
            object : IMqttActionListener {

                override fun onSuccess(token: IMqttToken?) {
                    onConnectionChanged(true)
                    subscribeToSensorTopic()
                }

                override fun onFailure(
                    token: IMqttToken?,
                    exception: Throwable?
                ) {
                    onConnectionChanged(false)
                    exception?.printStackTrace()
                }
            }
        )
    }

    private fun subscribeToSensorTopic() {
        try {
            if (client.isConnected) {
                client.subscribe(sensorTopic, 0)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun publishCommand(command: String) {
        if (!client.isConnected) return

        try {
            val message = MqttMessage(
                command.toByteArray(Charsets.UTF_8)
            )

            message.qos = 0

            client.publish(commandTopic, message)

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun disconnect() {
        if (client.isConnected) {
            client.disconnect()
        }

        onConnectionChanged(false)
    }
}
