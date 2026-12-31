# Changelog

Todos los cambios notables de este mod se documentan aquí. El formato sigue
[Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/) y el versionado, [SemVer](https://semver.org/lang/es/).

## [Unreleased]

### Added
- **Taxi** (`taxi`): 4 asientos, 27 espacios, amarillo y con letrero en el techo; se maneja como el Twingo.
- **Autobús urbano** (`buseta`): 11 asientos, 27 espacios, ventanas translúcidas, letrero de ruta y unos 45 km/h.
- **Bicicleta** (`bicicleta`): 1 asiento y cesta de 9 espacios. No gasta combustible sino hambre, se inclina en las curvas, tiene timbre y su propio logro. El motor reforzado y el tanque grande no le sirven.
- Motor y bocina propios para cada tipo de vehículo (Yipao, moto, tres ruedas, chiva, Twingo y chalupa), en vez del minecart y los bloques musicales de Minecraft. El motor pasa del ralentí a la marcha según la velocidad (`EngineMix`) y la bocina tiene subtítulo. Cliente y servidor deben ser de la misma versión.
- Mejoras de vehículo: motor reforzado, tanque grande, baúl ampliado y llantas de taco. Se montan con clic derecho, se conservan al romper el vehículo y tienen receta y dos logros. Cliente y servidor deben ser de la misma versión.
- Siete logros en una pestaña propia.
- Traducciones `es_co` y `es_mx`: en esos idiomas el mod salía en inglés.
- Mantener `R` 0,75 s apaga la radio al instante (pulsación corta sigue cambiando de pista); lógica en `HoldDetector` con tests.
- `radioRange` en `garage-client.json` (1 a 64 bloques, por defecto 28) para el alcance de la radio.
- Radio local: las canciones se leen de `config/garage/radio/` (hasta 127 `.ogg`, orden alfabético, releídas en segundo plano al pulsar `R`) y la barra de acción muestra el nombre del archivo, calculado en el cliente con el estado sincronizado; sin archivos avisa con `message.garage.radio.empty`. El sonido se construye por código (`RadioSound.getOrResolve`), así que se eliminan `sounds.json`, `GarageSounds` y las ranuras `track_1..3.ogg` (eventos `garage:chiva_radio_*`, aún sin publicar). `RadioPayload` ahora solo lleva el conteo de canciones (acotado a `0..127` en el servidor): cliente y servidor deben ser de la misma versión. La pista que ya no existe en la carpeta de un jugador no suena (no da la vuelta). El aviso de combustible se pausa 3 s tras pulsar `R`. Lógica pura en `RadioTracks` con tests.

### Fixed
- Quien viaja en la punta de un vehículo largo (chiva o autobús) ya no se asfixia al arrimarse a una pared.
- La cámara exterior se aleja en los vehículos largos; antes quedaba dentro del techo de la chiva.
- El pasajero de la moto ya ve el camino: su puesto va más atrás y más alto, sobre un sillín trasero elevado; antes la espalda del conductor le tapaba toda la pantalla.

### Changed
- Balance general y funcionalidades compartidas: radio espacial (`R`) habilitada también en el **Yipao** y el **Renault Twingo** (subtítulo unificado a *"Suena la radio del vehículo"*); **Yipao** diferenciado como todoterreno de carga (`36` casillas, `~49 km/h` y `0.68 b/t` en `VehicleTuning.WILLYS`) frente al **Twingo** compacto urbano (`18` casillas, `58 km/h`); factor de masa por vehículo (`impactMultiplier` en `VehicleSpec` y `RunOverMath`) para que Chiva (`1.60x`) y Yipao (`1.20x`) golpeen más duro que la moto (`0.50x`); y recetas ajustadas para exigir `minecraft:chest` en Yipao y Chalupa y subir la Chiva a bloques de hierro y 2 cofres.
- Nombre visible del carro cambiado de `Carro` / `Car` a `Yipao` en `en_us.json`, `es_es.json` y `es_ar.json` (manteniendo `garage:car` estable) y vista en primera persona ampliada en `CarModels` y `VehicleSpecs.CAR` (carpa y barra superior `+6 px`, volante bajado al tablero y asientos delanteros en `(±0.40, 0.80, 0.12)`).
- Vista del conductor de la Chiva ampliada (`VehicleSpecs.CHIVA`, `ChivaModels` y `chiva.png`): asientos delanteros en `(±0.48, 1.36, 1.30)`, dintel reducido a `2 px` (`-36..-34`), capó/parrilla/tablero bajados `2 px`, parabrisas ampliado a `14 px` con tinte limpio sin reflejos opacos.
- Modelo del motocarguero 200cc (`MotocargueroModels`) renovado a escala `0.625x` (`25.6 px/bloque`): tanque y faldones teñibles con calcomanías `200`/`200cc`, motor aletado con eje cardán y diferencial, sillín escalonado, mampara metálica calada con respaldo acolchado, platón de acero corrugado con barandillas tubulares y compuerta con pasadores, guardafangos cromados con faldones y 3 ruedas 18×18 (rin delantero plateado y traseras negras de 5 pernos).
- Reducida la vibración de ralentí al estar detenidas en `MotorcycleModels`, `MotocarroModels` y `MotocargueroModels`.
- Nombre visible de la moto cambiado de `Motocicleta` / `Motorcycle` / `Moto` a `Yamaha XTZ 125` en `en_us.json`, `es_es.json` y `es_ar.json` (manteniendo el identificador `garage:motorcycle`).
- Modelo del motocarro Bajaj RE / "Torito" (`MotocarroModels`) renovado a escala `0.625x` (`25.6 px/bloque`): carenado frontal esculpido sobre el arco delantero, parrilla negra `RE` con doble faro redondo y direccionales ámbar, parabrisas inclinado translúcido, capota de lona negra con ventanas trasera y laterales, paneles acolchados cafés en rombos, compuerta trasera ventilada `RE` con pilotos verticales y 3 ruedas 16×16 con rines estampados sin z-fighting.
- Modelo de la moto Yamaha XTZ 125 (`MotorcycleModels`) renovado con mayor resolución de detalle (escala 0.60x): aletas de tanque teñibles con calcomanías `XTZ` / `YAMAHA`, tapas blancas `MONOCROSS`, bandera de Colombia pintada en el guardafango trasero, motor monocilíndrico aletado con tapa redonda, basculante de aluminio con cubrecadena, escape elevado con escudo plateado, manillar con barra transversal, fuelles acanalados y ruedas huecas de radios 20×20 de 16 lados regulares con disco de freno sin z-fighting.

### Added
- Chalupa fluvial colombiana de 6 asientos (`ChalupaModels`, `VehicleSpecs.CHALUPA`): soporte acuático con flotación (`VehicleMath.buoyancyVy`), tracción en agua (`VehiclePhysics`), colocación directa sobre el agua (`VehicleItem.use`), radio espacial de 3 pistas (`R`, compartida con la Chiva), casco en V teñible (`#1488D8` por defecto), quilla azul marino, franja roja y blanca, techo rojiblanco con parrilla, maleta colombiana y bicicleta, matrícula `RN° 10320643`, escalerilla lateral, 6 asientos en franjas rojas y azules, bandera ondeante, motor fuera de borda `YAMAHA` que gira con la dirección y hélice activa, bodega de 36 casillas, manejo `VehicleTuning.CHALUPA` (~61 km/h), receta (`PGP / IFI / PBP`) y traducciones.
- Renault Twingo de 4 asientos (primera generación): carrocería monovolumen teñible (gris plata `#C4CBD2` por defecto), bómperes bitono con exploradoras, faros redondeados, tomas de aire en el capó, placas `twingo`, emblemas Renault, calcomanía floral lateral, tablero con velocímetro central y perillas de clima, volante giratorio, 4 asientos en tela cuadriculada, vidrios translúcidos con limpiaparabrisas, antena de techo, 4 rines de 5 radios, baúl trasero de 27 casillas, manejo `VehicleTuning.TWINGO` (~58 km/h), receta, ítem y traducciones (`TwingoModels`, `VehicleSpecs.TWINGO`).
- Pestaña creativa propia del mod (`Garage`, `itemGroup.garage.main`) con icono de Chiva y todos los vehículos del catálogo (`ModVehicles`).
- Chiva colombiana (bus escalera, ~8 bloques de largo): 8 asientos en 4 filas (cabina de conductor + copiloto y 3 bancas abiertas), hitbox fija `3.6 × 3.75`, capacete/parrilla de carga en el techo de 54 casillas (cofre de 6 filas), radio espacial de 3 pistas (`R`, con `radioVolume` en `garage-client.json` y ranuras `track_1..3.ogg` en `sounds.json`), parabrisas transparente, capó, guardabarros y faldones teñibles (rojo anaranjado por defecto), parrilla cromada, placas `TBJ 274`, frisos y paneles decorativos, techo azul con ventanillas superiores, escalera trasera, 4 llantas de camión, manejo `VehicleTuning.CHIVA` (~40 km/h), receta y traducciones.
- Motocarguero (trimoto de carga 200cc): 1 asiento con respaldo, platón de carga de 54 casillas (cofre de 6 filas), carenado y tanque teñibles (blanco glaciar por defecto), mampara con rejilla, barandas y compuerta, manejo `VehicleTuning.MOTOCARGUERO` (~47 km/h), receta y traducciones.
- Los baúles admiten de 1 a 6 filas (antes, hasta 3).
- `VehicleResourcesTest` y `ClientVehiclesTest` comprueban que cada vehículo de `VehicleSpecs.ALL` tenga traducciones, ítem, modelo, textura, receta y modelo de cliente: lo que falte ya no se descubre jugando.
- Motocarro urbano (Bajaj RE / "Torito") de 3 asientos (1 conductor + 2 pasajeros): configuración Delta de 3 ruedas, baúl de 18 casillas, carrocería teñible con tintes vanilla (blanco glaciar por defecto), lona de techo negra y receta de crafteo.
- Física y cinemática del motocarro: balanceo centrífugo (*body roll*) hacia el exterior de las curvas, radio de giro cerrado, suspensión reactiva, vibración en ralentí con el motor encendido y bocina aguda.
- Modelo nativo del motocarro en dos capas (`BODY` tintable y `TRIM` fija) con lienzo UV 256x256 (`MotocarroModels`).
- Moto Enduro (Yamaha XTZ 125) de 2 asientos en tándem: tuning ágil `VehicleTuning.ENDURO`, inclinación lateral dinámica (*lean angle*) al doblar en curvas, alforja de 9 casillas, color teñible con tintes (azul Yamaha Racing Blue por defecto) y receta de crafteo.
- Modelo 3D y renderizador nativo (`MotorcycleModels`) en dos capas con horquilla inclinada (*rake* -24°), ruedas de radios (rin 21" / 18") y vibración en ralentí.
- Base común (`MotorVehicleEntity`, `VehicleItem`, `EngineSound`) para compartir colisiones, inventario, combustible, atropellos (`runOver`) y sonido de motor parametrizado entre todos los vehículos.

### Changed
- `VehicleAnimation` recibe el radio de rueda y la inclinación al crearse, `ClientVehicles` registra cada modelo con un solo `ModelDef`, `ModelKit.moveChassis` comparte el ralentí y balanceo del motocarro y el motocarguero, y `VehicleTuning` anota el campo de cada número.
- Las ruedas de radios de la moto y el motocarguero se construyen con `ModelKit.addWheel` en vez de repetir el mismo bloque; la geometría horneada de los cuatro modelos es idéntica.
- La animación visual sale de `MotorVehicleEntity` a `physics/VehicleAnimation`, con pruebas, y la entidad queda más corta.
- `engineVolume` pasa de `garage.json` a un `config/garage-client.json` propio, que solo lee el cliente: es un ajuste de cliente y no debía mezclarse con las reglas del servidor. El valor que hubiera en `garage.json` se copia al cargar cualquiera de las dos configs (la del servidor o la del cliente, si aún no existe `garage-client.json`), así que da igual cuál arranque primero.
- `GarageConfig` pasa al paquete `config` y los paquetes de red (`HornPayload`, `TuningSyncPayload`, `SyncedTunings`) a `network`, como pide la guía de estructura.
- La descripción del mod en `fabric.mod.json` pasa a inglés y su traducción (`modmenu.descriptionTranslation.garage`) vive en los tres archivos de idioma.
- `RunOverRules` (en `physics/`) agrupa la sección `runOver` de la config; `ModelKit.IdleVibration` comparte el ralentí de los modelos; `DismountLocator` ya no cambia la postura del pasajero por su cuenta.
- Un solo `MotorVehicleEntity` para todos los vehículos, descrito por un `VehicleSpec` (`VehicleSpecs`): añadir uno ya no obliga a tocar el registro, el ítem ni el arranque del cliente. `MotorcycleEntity` y `MotocarroEntity` desaparecen; los identificadores de entidad, ítem y config no cambian, así que las partidas guardadas siguen funcionando.
- Un solo `VehicleRenderer` (con `ClientVehicles`) en lugar de tres renderers casi idénticos; los modelos comparten atajos en `ModelKit`.
- Los vehículos se declaran con `VehicleSpec.builder`, que nombra cada dato en lugar de un constructor de 14 números seguidos.
- Los registros pasan a `ModVehicles.register()`, llamado desde `onInitialize`.
- `CarEntity`, `CarItem`, `CarConfig` y `CarEngineSound` pasan a llamarse `MotorVehicleEntity`, `VehicleItem`, `GarageConfig` y `EngineSound` porque sirven a todos los vehículos.
- `VehiclePhysics`, `VehicleTuning` y `VehicleInput` (antes `Car*`) y el baúl (`ChestVehicleEntity`) salen de la entidad; el registro de renderers usa `EntityRenderers`, sin la API obsoleta de Fabric.
- El atropello y la salida de pasajeros salen de la entidad a `RunOverPusher` y `DismountLocator`; la matemática sin Minecraft, a `VehicleMath` (con pruebas).
- `installMod` y `exportMod` ya no se enganchan a `assemble`: se ejecutan a mano. La versión de JUnit se mueve a `gradle.properties` y se añade `.editorconfig`.
- El README documenta el rango de cada opción.
- `VehicleSpec` valida sus datos al crearse y `ModVehicles` rechaza ids repetidos: un dato imposible detiene el arranque en lugar de dar un vehículo roto.
- El tope de velocidad del atropello vive en `RunOverMath`, probado, y `VehicleTuning` se serializa con `toArray`/`fromArray`.

### Fixed
- La migración de `engineVolume` vive en `LegacyConfigMigration` y no pierde el valor: si no se puede crear `garage-client.json`, `garage.json` se deja intacto y el aviso del log ya no dice que migró. `ConfigFiles` comparte con las dos configs la copia `.bak` y la escritura con aviso.
- Si el cliente carga su config antes que la del servidor, `garage-client.json` nace con el `engineVolume` que aún tenga `garage.json` en lugar de pisarlo con el valor por defecto.
- Las criaturas ya no se suben solas a la moto al chocar con ella (`VehicleSpec.mobsCanBoard`).
- Un valor `null` en una clave simple de `garage.json` (`"maxFuel": null`) conserva el valor por defecto en vez de leerse como 0.
- `VehicleSpec.Horn` rechaza al crearse una bocina sin sonido o con volumen no positivo, en vez de fallar en el primer bocinazo.
- Los jugadores de la moto se sientan sobre el sillín: el anclaje estaba 0.4 bloques por debajo y quedaban hundidos en el motor.
- Un `garage.json` con bytes que no son UTF-8 se trata como corrupto (`.bak` y regeneración), y la config se escribe de forma atómica.
- El servidor decide si el tanque está lleno al repostar; el cliente ya no lo adivina con su config local.
- Un `garage.json` corrupto ahora se guarda como `garage.json.bak` y se regenera con los valores por defecto, en lugar de dejarlo intacto y jugar sin avisar.
- Los valores fuera de rango (`maxFuel`, `fuelPerItem`, `engineVolume` y `runOver`) se corrigen **y se avisan en el log**.
- `maxFuel` y `fuelPerItem` tienen tope (1 000 000): antes un valor enorme desbordaba el cálculo del porcentaje de combustible.
- Un número fuera del rango de `int` en la config se satura en lugar de dar la vuelta.
- `VehicleTuning` rechaza valores por encima de límites razonables (velocidad, aceleración, distancia entre ejes, etc.) y NaN.
- El servidor acota la velocidad medida en los atropellos a la `maxSpeed` del vehículo, y su zona de búsqueda con ella.
- Un atropello con `pushSpeed` en 0 y el vehículo parado ya no genera una dirección NaN.
- El manejo de cada vehículo lo manda el servidor al conectar (`TuningSyncPayload`) y el cliente deja de usar el suyo. Lo recibido vive en `SyncedTunings`, que solo usa el cliente, así que en un mundo integrado el servidor nunca lee lo que recibió su cliente.
- Cada vehículo suelta su propio ítem (`getDropItem` ya no cae por defecto en el Jeep).
- Un vehículo aparcado (sin conductor, en el suelo y quieto) solo recalcula su física cada 10 ticks, que basta para detectar que le quitaron el suelo.
- El servidor ya no calcula animaciones (ruedas, dirección, inclinación) que solo se ven en el cliente.

## [1.0.0] - 2026-11-10

### Added
- Jeep Willys "Yipao" de 4 asientos: combustible, baúl de 27 espacios, colores con tintes, bocina, atropello y empuje
  de criaturas, y sin daño de caída para los pasajeros.
- Física de manejo (tracción, dirección según la velocidad, derrape con freno de mano) y suspensión visual.
- Configuración en `config/garage.json` (combustible, volumen del motor, manejo y atropello).
- Traducciones en inglés, español de España y español de Argentina.
