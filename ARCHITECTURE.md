# MyBridge architecture (planned)

## Devices
- Android: Samsung Galaxy A30s, Android 11; SIM remains in this device.
- iOS: iPhone 16; user interface and companion client.

## Proposed data flow
Android telephony APIs -> local Android service -> authenticated encrypted transport -> iOS companion UI.

Transport candidates:
- Bluetooth LE for discovery, pairing, and low-bandwidth control messages.
- Wi-Fi LAN/hotspot for larger payloads and potentially lower-latency local data.
A transport selection/benchmark layer should choose a reachable path; do not assume BLE and Wi-Fi can be used interchangeably without implementing discovery, reconnection, and security.

## Security requirements
- Pair using a one-time QR code or short-lived pairing secret.
- Authenticate both devices; reject unknown peers.
- Use modern authenticated encryption (for example TLS 1.3 over an authenticated channel, or a reviewed Noise protocol implementation).
- Never log SMS bodies, phone numbers, or call metadata by default.
- Store secrets in Android Keystore and iOS Keychain.
- Provide a visible disconnect/revoke-pairing control.

## Call handling reality
CallKit is not a generic remote-control API for Android SIM calls. A call shown in the iOS app and actual cellular call audio bridging are separate problems. The latter requires a supported telephony/SIP/carrier route or another explicitly supported audio path. Do not promise answer/hang-up/audio relay until a real device proof-of-concept succeeds.

## Protocol sketch (not implemented)
- `PAIR_HELLO`: protocol version, ephemeral public key, nonce.
- `PAIR_ACCEPT`: peer identity, key confirmation.
- `SMS_EVENT`: message metadata and body, encrypted end-to-end.
- `CALL_EVENT`: incoming/outgoing state metadata.
- `HEARTBEAT`: liveness and link quality.
All messages need versioning, replay protection, size limits, and strict schema validation.
