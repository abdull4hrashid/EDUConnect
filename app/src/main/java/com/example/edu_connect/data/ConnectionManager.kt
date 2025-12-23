package com.example.edu_connect.data

import android.content.Context
import android.util.Log
import com.google.android.gms.nearby.Nearby
import com.google.android.gms.nearby.connection.AdvertisingOptions
import com.google.android.gms.nearby.connection.ConnectionInfo
import com.google.android.gms.nearby.connection.ConnectionLifecycleCallback
import com.google.android.gms.nearby.connection.ConnectionResolution
import com.google.android.gms.nearby.connection.ConnectionsClient
import com.google.android.gms.nearby.connection.DiscoveredEndpointInfo
import com.google.android.gms.nearby.connection.DiscoveryOptions
import com.google.android.gms.nearby.connection.EndpointDiscoveryCallback
import com.google.android.gms.nearby.connection.Payload
import com.google.android.gms.nearby.connection.PayloadCallback
import com.google.android.gms.nearby.connection.PayloadTransferUpdate
import com.google.android.gms.nearby.connection.Strategy
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ConnectionManager(private val context: Context) {

    private val packageName = context.packageName
    private val connectionsClient: ConnectionsClient = Nearby.getConnectionsClient(context)
    private val strategy = Strategy.P2P_STAR

    // State
    private val _isAdvertising = MutableStateFlow(false)
    val isAdvertising = _isAdvertising.asStateFlow()

    private val _isDiscovering = MutableStateFlow(false)
    val isDiscovering = _isDiscovering.asStateFlow()

    private val _connectedEndpoints = MutableStateFlow<List<String>>(emptyList())
    val connectedEndpoints = _connectedEndpoints.asStateFlow()

    private val _discoveredEndpoints = MutableStateFlow<List<DiscoveredEndpoint>>(emptyList())
    val discoveredEndpoints = _discoveredEndpoints.asStateFlow()

    // For simplicity, we just expose the latest payload received. 
    // In a real app, use a SharedFlow or Channel for events.
    private val _incomingPayloads = MutableStateFlow<Pair<String, Payload>?>(null)
    val incomingPayloads = _incomingPayloads.asStateFlow()

    private val _transferUpdates = MutableStateFlow<Pair<String, PayloadTransferUpdate>?>(null)
    val transferUpdates = _transferUpdates.asStateFlow()

    data class DiscoveredEndpoint(val id: String, val name: String)

    // Callbacks
    var onConnectionEstablished: ((String) -> Unit)? = null

    private val payloadCallback = object : PayloadCallback() {
        override fun onPayloadReceived(endpointId: String, payload: Payload) {
            _incomingPayloads.value = endpointId to payload
        }

        override fun onPayloadTransferUpdate(endpointId: String, update: PayloadTransferUpdate) {
            _transferUpdates.value = endpointId to update
        }
    }

    private val connectionLifecycleCallback = object : ConnectionLifecycleCallback() {
        override fun onConnectionInitiated(endpointId: String, info: ConnectionInfo) {
            // Automatically accept implementation for demo. 
            // Real app should show a prompt.
            connectionsClient.acceptConnection(endpointId, payloadCallback)
        }

        override fun onConnectionResult(endpointId: String, result: ConnectionResolution) {
            if (result.status.isSuccess) {
                val current = _connectedEndpoints.value.toMutableList()
                current.add(endpointId)
                _connectedEndpoints.value = current
                
                onConnectionEstablished?.invoke(endpointId)

                // Stop discovery/advertising once connected (optional, but good for stability in 1:1)
                // stopDiscovery()
                // stopAdvertising()
            }
        }

        override fun onDisconnected(endpointId: String) {
            val current = _connectedEndpoints.value.toMutableList()
            current.remove(endpointId)
            _connectedEndpoints.value = current
        }
    }

    private val endpointDiscoveryCallback = object : EndpointDiscoveryCallback() {
        override fun onEndpointFound(endpointId: String, info: DiscoveredEndpointInfo) {
            val current = _discoveredEndpoints.value.toMutableList()
            current.add(DiscoveredEndpoint(endpointId, info.endpointName))
            _discoveredEndpoints.value = current
        }

        override fun onEndpointLost(endpointId: String) {
            val current = _discoveredEndpoints.value.toMutableList()
            current.removeAll { it.id == endpointId }
            _discoveredEndpoints.value = current
        }
    }

    fun startAdvertising(nickName: String) {
        val options = AdvertisingOptions.Builder().setStrategy(strategy).build()
        connectionsClient.startAdvertising(
            nickName,
            packageName,
            connectionLifecycleCallback,
            options
        ).addOnSuccessListener {
            _isAdvertising.value = true
        }.addOnFailureListener {
            Log.e("ConnectionManager", "Advertising failed: ${it.message}")
            if (it.message?.contains("STATUS_ALREADY_ADVERTISING") == true) {
                 _isAdvertising.value = true
            }
        }
    }

    fun stopAdvertising() {
        connectionsClient.stopAdvertising()
        _isAdvertising.value = false
    }

    fun startDiscovery() {
        val options = DiscoveryOptions.Builder().setStrategy(strategy).build()
        connectionsClient.startDiscovery(
            packageName,
            endpointDiscoveryCallback,
            options
        ).addOnSuccessListener {
            _isDiscovering.value = true
        }.addOnFailureListener {
            Log.e("ConnectionManager", "Discovery failed: ${it.message}")
            if (it.message?.contains("STATUS_ALREADY_DISCOVERING") == true) {
                 _isDiscovering.value = true
            }
        }
    }

    fun stopDiscovery() {
        connectionsClient.stopDiscovery()
        _isDiscovering.value = false
    }

    fun requestConnection(endpointId: String, myName: String) {
        connectionsClient.requestConnection(
            myName,
            endpointId,
            connectionLifecycleCallback
        )
    }

    fun sendPayload(payload: Payload) {
        if (_connectedEndpoints.value.isNotEmpty()) {
            connectionsClient.sendPayload(_connectedEndpoints.value, payload)
        }
    }
}
