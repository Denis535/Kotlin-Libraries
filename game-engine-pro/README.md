# Overview

These are the basic modules for further development of the game engine.

# Reference

###### Main Module

The game-engine-pro module is the main module of my engine.
It is built on the SDL library and provides the application lifecycle, main loop, windowing, input handling, content loading, data storage and some other utilities.

```
com.denis535.game_engine_pro
- Engine, ClientEngine, ServerEngine
- Utils

com.denis535.game_engine_pro.display
- Display
- Cursor
- Window

com.denis535.game_engine_pro.video
- VideoEngine

com.denis535.game_engine_pro.audio
- AudioEngine

com.denis535.game_engine_pro.input
- Touchscreen
- Mouse
- Keyboard
- Gamepad

com.denis535.game_engine_pro.utils
- Content
- Storage
```

###### Content Module

The game-engine-pro-content module provides the engine's asset types, as well as decoders and encoders for common file formats.

```
com.denis535.game_engine_pro.content.video.image
- Image
- AnimatedImage

com.denis535.game_engine_pro.content.video.videoclip
- VideoClip

com.denis535.game_engine_pro.content.video.font
- Font

com.denis535.game_engine_pro.content.audio.audioclip
- AudioClip

com.denis535.game_engine_pro.content.scene
- Scene
- Node
- Mesh
- Skin
- Camera
- Light
- AnimationClip
- Material

com.denis535.game_engine_pro.utils.json
- JsonDecoder, JsonEncoder

com.denis535.game_engine_pro.utils.webp
- WebpDecoder, WebpEncoder

com.denis535.game_engine_pro.utils.webm
- WebmDecoder

com.denis535.game_engine_pro.utils.ttf
- TtfDecoder

com.denis535.game_engine_pro.utils.ogg
- OggDecoder

com.denis535.game_engine_pro.utils.gltf
- GltfDecoder
```

###### Utility Module

The game-engine-pro-utility module provides math types and functions, as well as static and dynamic transforms.
It uses the same left-handed coordinate system as Unity (+X == right, +Y == up, +Z == forward).

```
com.denis535.game_engine_pro
- Math
- Vector2, Vector2I
- Vector3, Vector3I
- Vector4, Vector4I
- Quaternion
- Matrix4x4
- Transform, StaticTransform, DynamicTransform
```

# Api Reference

For more details, see the API reference:

- https://github.com/Denis535/Kotlin-Libraries/blob/main/game-engine-pro/api-reference/game-engine-pro/game-engine-pro.txt
- https://github.com/Denis535/Kotlin-Libraries/blob/main/game-engine-pro/api-reference/game-engine-pro-content/game-engine-pro-content.txt
- https://github.com/Denis535/Kotlin-Libraries/blob/main/game-engine-pro/api-reference/game-engine-pro-utility/game-engine-pro-utility.txt

# Platforms

This supports only two platforms:

- Windows
- Linux

# Articles

- https://medium.com/techtrends-digest/b9dd335c5c04

# Example

- https://github.com/Denis535/KotlinGameExample

# Links

- https://denis535.github.io
- https://github.com/Denis535/Kotlin-Libraries/tree/main/game-engine-pro
- https://central.sonatype.com/artifact/io.github.denis535/game-engine-pro
- https://central.sonatype.com/artifact/io.github.denis535/game-engine-pro-content
- https://central.sonatype.com/artifact/io.github.denis535/game-engine-pro-utility
