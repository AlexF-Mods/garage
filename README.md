# Garage

Fabric, Minecraft 26.3, Java 25. Vehículos para Minecraft. Incluye un Jeep Willys "Yipao" cafetero de 4
asientos, una moto Enduro (Yamaha XTZ 125) de 2 asientos, un Motocarro urbano (Bajaj RE / "Torito") de 3 asientos, un
Motocarguero (trimoto de carga 200cc) con platón, una Chiva colombiana (bus escalera) de 8 asientos con capacete, un
Renault Twingo compacto de 4 asientos, una Chalupa fluvial colombiana de 6 asientos con motor fuera de borda, un Taxi
amarillo de 4 asientos, un Autobús urbano (buseta) de 11 asientos y una Bicicleta con cesta, con combustible, baúl,
colores, bocina y física reactiva; el mod está pensado para sumar más vehículos. Hay que tener el mod en cliente y
servidor.

## Uso

- **Poner el vehículo:** clic derecho con el ítem sobre un bloque (la Chalupa también se puede poner directamente sobre el agua). Queda mirando hacia donde miras.
- **Subir:** clic derecho sobre el vehículo. El primer jugador en subir conduce (4 asientos en el Yipao y en el Twingo, 2 en tándem en la moto, 3 en el motocarro, 1 en el motocarguero, 8 en la chiva, 6 en la chalupa, 4 en el taxi, 11 en el autobús y 1 en la bicicleta).
- **Bajar:** shift. Sales por la puerta o costado de tu asiento; si ese lado está tapado, por el otro.
- **Combustible:** clic derecho con carbón o carbón vegetal. Cada unidad da 80 s de acelerador y el tanque lleno 10 min.
  Solo se gasta mientras aceleras o retrocedes. El nivel aparece en la barra de acción mientras conduces.
- **Bicicleta:** no lleva combustible: pedalear gasta hambre, más o menos la mitad que correr. Sin comida suficiente para correr (6 puntos o menos) no avanza.
- **Color:** clic derecho con cualquier tinte.
- **Baúl / alforja:** shift + clic derecho sobre el vehículo (36 espacios en el Yipao y en la chalupa, 18 en el Twingo y en el motocarro, 54 en el platón del motocarguero y en el capacete de la chiva, 27 en el taxi y en el autobús, y 9 en la moto y en la cesta de la bicicleta).
- **Mejoras:** clic derecho con una mejora en la mano (ver [Mejoras](#mejoras)).
- **Romperlo:** golpéalo como a un bote. Suelta el ítem con su color, su nombre y sus mejoras, y lo que haya en el baúl.

### Manejo

| Tecla | Acción |
|---|---|
| W / S | Acelerar / frenar y retroceder |
| A / D | Girar |
| Espacio | Freno de mano: frena y, en curva, derrapa |
| H | Bocina (se puede cambiar en Controles → Garage) |
| R | Radio en Yipao, Twingo, Taxi, Chiva, Autobús y Chalupa: enciende, cambia entre tus canciones de `config/garage/radio/` (hasta 127 `.ogg`) y apaga al terminar la lista; **mantener `R`** (0,75 s) la apaga al instante (se puede cambiar en Controles → Garage) |

- Velocidad máxima hacia adelante de unos 49 km/h en el Yipao (14 km/h en reversa), 68 km/h en la moto Enduro, 52 km/h en el motocarro, 47 km/h en el motocarguero, 40 km/h en la chiva, 58 km/h en el Renault Twingo (16 km/h en reversa), 61 km/h en la Chalupa sobre el agua (14 km/h en reversa), 58 km/h en el Taxi, 45 km/h en el Autobús y 32 km/h en la Bicicleta. Los vehículos terrestres suben bloques completos sin saltar.
- La dirección depende de la velocidad: a baja velocidad gira cerrado (radio de unos 2.5 bloques) y a alta se endurece.
  En reversa el giro se invierte, como en un carro real.
- En el agua los vehículos terrestres se hunden despacio y no tienen tracción; la Chalupa flota y navega exclusivamente en el agua (si se vara en tierra frena en seco). El vehículo amortigua las caídas: los pasajeros no reciben daño.
- Desde unos 7 km/h aparta a las criaturas que tiene delante y desde 18 km/h además las lastima. A otros jugadores
  solo los empuja.

### Mejoras

Cada vehículo admite una de cada tipo. No se desmontan: van con el vehículo al romperlo y volver a ponerlo, y salen en la descripción del ítem. Si una no le sirve o ya la tiene, avisa y no se gasta. Con `comerciocriollo`, el mecánico también las vende.

| Mejora | Qué hace | No le sirve a |
|---|---|---|
| Motor reforzado (`motor_reforzado`) | 20 % más de velocidad máxima y 35 % más de aceleración | Bicicleta |
| Tanque grande (`tanque_grande`) | El doble de combustible (20 min) | Bicicleta |
| Baúl ampliado (`baul_ampliado`) | 18 espacios más, hasta 54 | Motocarguero y chiva, que ya tienen 54 |
| Llantas de taco (`llantas_taco`) | Frena con un 60 % más de fuerza, derrapa menos y gira más cerrado a velocidad alta | Chalupa |

### Receta

| Ítem | Receta |
|---|---|
| Yipao | `IGI` / `IFI` / `KCK` con lingotes de hierro (`I`), panel de vidrio (`G`), horno (`F`), lana negra (`K`) y cofre (`C`) |
| Moto | ` H ` / `IFI` / `KWK` con barrotes de hierro (`H`), lingotes (`I`), horno (`F`), lana negra (`K`) y cuero (`W`) |
| Motocarro | `LGL` / `IFI` / `KCK` con cuero (`L`), vidrio (`G`), lingotes (`I`), horno (`F`), lana negra (`K`) y cofre (`C`) |
| Motocarguero | `BLC` / `IFI` / `KBK` con barrotes de hierro (`B`), cuero (`L`), cofre (`C`), lingotes (`I`), horno (`F`) y lana negra (`K`) |
| Chiva | `PGP` / `BFB` / `CKC` con tablones de madera (`P`), panel de vidrio (`G`), bloques de hierro (`B`), horno (`F`), cofres (`C`) y lana negra (`K`) |
| Renault Twingo | `GGG` / `IFI` / `KCK` con panel de vidrio (`G`), lingotes de hierro (`I`), horno (`F`), lana negra (`K`) y cofre (`C`) |
| Chalupa | `PCP` / `GFG` / `IBI` con tablones de madera (`P`), cofre (`C`), panel de vidrio (`G`), horno (`F`), lingotes (`I`) y cualquier bote vanilla (`B`) |
| Taxi | `YLY` / `IFI` / `KCK` con tinte amarillo (`Y`), lámpara de redstone (`L`), lingotes de hierro (`I`), horno (`F`), lana negra (`K`) y cofre (`C`) |
| Autobús urbano | `GGG` / `BFB` / `KCK` con panel de vidrio (`G`), bloques de hierro (`B`), horno (`F`), lana negra (`K`) y cofre (`C`) |
| Bicicleta | `L S` / `III` / `K K` con cuero (`L`), palo (`S`), lingotes de hierro (`I`) y lana negra (`K`) |
| Motor reforzado | `IRI` / `BFB` / `IDI` con bloques de hierro (`I`), bloque de redstone (`R`), varas de blaze (`B`), alto horno (`F`) y diamante (`D`) |
| Tanque grande | `III` / `BCB` / `III` con lingotes de hierro (`I`), cubos (`B`) y bloque de cobre (`C`) |
| Baúl ampliado | `LCL` / `CIC` / `LCL` con cuero (`L`), cofres (`C`) y bloque de hierro (`I`) |
| Llantas de taco | `KSK` / `SIS` / `KSK` con bloques de algas secas (`K`), bolas de slime (`S`) y bloque de hierro (`I`) |

## Configuración

`config/garage.json` se crea al primer arranque. Las claves que falten se completan con su valor por defecto y el
archivo se reescribe. Hay que reiniciar el juego (o el servidor) para aplicar cambios.

- Un valor fuera de rango se corrige al límite más cercano, se avisa en el log y el archivo se reescribe ya corregido (salvo si queda pendiente migrar `engineVolume`: ver
  `garage-client.json` más abajo).
  Un `tuning` inválido se sustituye entero por el manejo por defecto.
- Si el archivo no es JSON válido (o un valor tiene el tipo equivocado) se guarda como `garage.json.bak`, se crea
  uno nuevo con los valores por defecto y se avisa en el log. Si no se puede leer por permisos, se juega con los
  valores por defecto sin tocarlo.
- Es una config **de servidor**: en multijugador manda la del servidor. Al conectarse, el servidor envía a cada cliente
  el manejo de todos los vehículos, que reemplaza al suyo mientras dure la conexión. La moto, el motocarro, el
  motocarguero, la chiva, el Twingo, la chalupa, el taxi, el autobús y la bicicleta usan perfiles fijos del mod
  (`ENDURO`, `MOTOCARRO`, `MOTOCARGUERO`, `CHIVA`, `TWINGO`, `CHALUPA`, `BUSETA` y `BICICLETA`; el taxi comparte el
  del Twingo) y no leen `tuning`.

Las velocidades van en bloques/tick (1 b/t = 72 km/h) y los factores son lo que se conserva por tick
(1 = no frena, 0 = frena en seco).

| Clave | Por defecto | Rango | Qué hace |
|---|---|---|---|
| `maxFuel` | 12000 | 1 a 1 000 000 | Ticks de acelerador con el tanque lleno (el doble con el tanque grande) |
| `fuelPerItem` | 1600 | 0 a `maxFuel` | Ticks que suma cada carbón |
| `tuning.maxSpeed` / `maxReverse` | 0.6 / 0.2 | mayor que 0, hasta 3 | Velocidad máxima hacia adelante / en reversa (b/t) |
| `tuning.accel` / `reverseAccel` | 0.03 / 0.02 | mayor que 0, hasta 1 | Aceleración al arrancar (se suaviza al acercarse al máximo) |
| `tuning.brake` / `handbrake` | 0.04 / 0.035 | 0 a 1 | Velocidad que quita por tick el freno / el freno de mano |
| `tuning.rollingFriction` | 0.98 | 0 a 1 | Factor sin acelerar, en el suelo |
| `tuning.airDrag` / `waterDrag` | 0.995 / 0.85 | 0 a 1 | Factor en el aire / en el agua |
| `tuning.wheelBase` | 1.75 | mayor que 0, hasta 16 | Distancia entre ejes en bloques: más larga, giro más abierto |
| `tuning.maxSteerLow` / `maxSteerHigh` | 0.6 / 0.2 | 0 a menos de 1.57 | Ángulo máximo del volante (radianes) detenido / a velocidad máxima |
| `tuning.steerRate` | 0.1 | mayor que 0, hasta 1 | Cuánto se mueve el volante por tick (radianes) |
| `tuning.grip` | 0.3 | 0 a 1 | Factor de la velocidad lateral con agarre normal |
| `tuning.driftGrip` | 0.92 | 0 a 1 | Factor de la velocidad lateral con freno de mano (más alto, más derrape) |
| `tuning.driftYawBoost` | 1.6 | mayor que 0, hasta 10 | Cuánto más gira el vehículo mientras derrapa |
| `runOver.enabled` | true | true / false | Empujar y atropellar criaturas |
| `runOver.pushSpeed` | 0.1 | 0 a 10 | Velocidad desde la que empuja (b/t) |
| `runOver.damageSpeed` | 0.25 | `pushSpeed` a 10 | Velocidad desde la que además lastima (b/t) |
| `runOver.damagePerSpeed` | 25.0 | 0 a 1000 | Daño por cada b/t por encima de `damageSpeed` (a tope: 8.75, unos 4 corazones) |
| `runOver.knockback` | 1.2 | 0 a 10 | Fuerza del empuje a velocidad máxima |
| `runOver.hurtPlayers` | false | true / false | Lastimar también a otros jugadores |

### Config del cliente

`config/garage-client.json` solo la lee el cliente y no se sincroniza. Sigue las
mismas reglas de validación y copia de seguridad que `garage.json`.

| Clave | Por defecto | Rango | Qué hace |
|---|---|---|---|
| `engineVolume` | 0.6 | 0 a 1 | Volumen del motor (0 lo apaga) |
| `radioVolume` | 0.7 | 0 a 1 | Volumen de la radio de los vehículos (0 la silencia) |
| `radioRange` | 28 | 1 a 64 | Bloques a los que la radio deja de oírse (solo `.ogg` mono; dentro del vehículo siempre se oye) |

`engineVolume` vivía en `garage.json`: al cargar cualquiera de las dos configs (da igual cuál arranque primero), el valor que tuvieras allí se copia a este archivo si todavía
no existe, y `garage.json` deja de llevarlo. Un servidor dedicado que aún tenga la clave antigua también crea el archivo
(una vez), aunque no lo lee. Si no se puede crear, `garage.json` se deja intacto para no perder el valor (y entonces tampoco se escriben en él correcciones ni claves nuevas hasta el siguiente arranque). Si
`garage.json` está tan dañado que no se puede leer como JSON, el volumen se queda solo en su `.bak`.

El servidor calcula los atropellos con la velocidad que mide entre dos ticks, limitada a la `maxSpeed` del vehículo,
así que un cliente alterado no consigue más daño ni empuje del que permite el manejo.

## Desarrollo

```
./gradlew test        # pruebas de la física, la suspensión y la configuración
./gradlew build       # compila, prueba y deja el jar en build/libs/
```

El build solo escribe dentro del proyecto. Para copiar el jar a tu carpeta de mods, define `modsDir` (y,
opcionalmente, `exportDir`) en tu `~/.gradle/gradle.properties` o pásalo con `-PmodsDir=...`, y ejecuta a mano
`./gradlew installMod` (o `exportMod`); no se lanzan solas con `build`. `installMod` también borra los jars anteriores
de este mod en esa carpeta.

Sigue el patrón del bote vanilla: el cliente del conductor simula el movimiento y el servidor recibe la posición. El
combustible y el color viven en el servidor y se sincronizan; las ruedas, la suspensión y el sonido salen del
movimiento observado, así que se ven igual para todos sin paquetes extra.

| Clase | Responsabilidad |
|---|---|
| `MotorVehicleEntity` | Entidad única de todos los vehículos: estado, combustible, asientos e interacciones. Lo que cambia de uno a otro lo dicta su `VehicleSpec` |
| `ChestVehicleEntity` | Base con el baúl de 1 a 6 filas: guardado, menú, botín y vaciado al destruirse |
| `VehicleSpec`, `VehicleSpecs` | Datos de cada vehículo (tamaño, asientos, color, baúl, ruedas, motor, bocina, inclinación, manejo) y catálogo `ALL` |
| `ModSounds` | Sonidos propios: ralentí, marcha y bocina de cada tipo de motor |
| `ModVehicles`, `VehicleItem` | Registro de la entidad y el ítem de cada `VehicleSpec` (desde `onInitialize`) e ítem que lo pone conservando color y nombre |
| `RunOverPusher`, `DismountLocator` | Atropello y empuje de criaturas (servidor, con la velocidad acotada) y punto por donde baja cada pasajero |
| `upgrade/VehicleUpgrade`, `UpgradeSet` | Las mejoras y lo que cambian (manejo, filas de baúl, tanque): lógica pura |
| `upgrade/ModUpgrades`, `UpgradeItem` | Registro de los ítems de mejora y del componente `garage:upgrades`, que las guarda en el ítem del vehículo |
| `physics/VehiclePhysics` | Funciones puras del manejo: velocidad, volante, giro tipo bicicleta y derrape |
| `physics/VehicleMath` | Funciones puras de la entidad: rumbo, giro directo, salida, empuje, rodado, dirección visual y combustible |
| `physics/VehicleTuning`, `VehicleInput` | Parámetros de un vehículo (`WILLYS`, `ENDURO`, `MOTOCARRO`, `MOTOCARGUERO`, `CHIVA`, `TWINGO`, `CHALUPA`, `BUSETA`, `BICICLETA`) con sus límites, y entrada inmutable del conductor |
| `physics/VehicleAnimation` | Estado de animación visual (rodado, dirección, inclinación y suspensión), solo en el cliente |
| `physics/EngineMix` | Funciones puras del sonido del motor: volumen y tono de cada bucle según la velocidad |
| `physics/Suspension` | Resortes del cabeceo, el balanceo y el rebote (solo visual) |
| `config/GarageConfig`, `ClientConfig` | Leen, completan, validan y respaldan `config/garage.json` (servidor) y `config/garage-client.json` (cliente); `ConfigFiles` aporta la copia `.bak` y la escritura atómica |
| `network/HornPayload`, `RadioPayload`, `TuningSyncPayload` | Paquetes: bocina y radio (cliente → servidor) y manejo de cada vehículo (servidor → cliente, al conectar) |
| `network/SyncedTunings` | Manejo recibido del servidor, por id de vehículo; solo lo escribe y lo lee el cliente |
| `client/GarageClient` | Teclas del conductor, bocina, radio, recepción del manejo y arranque del sonido del motor/radio |
| `client/ClientVehicles`, `VehicleRenderer` | Tabla de modelos por vehículo y renderer común (carrocería teñida + resto sin teñir) |
| `client/ModelKit` | Atajos comunes de los modelos: capas, cubos, piezas opcionales, ruedas y suspensión |
| `client/CarModels` | Modelo del Jeep en dos capas, ruedas, suspensión y bandera |
| `client/MotorcycleModels` | Modelo de la moto XTZ en dos capas, horquilla inclinada (rake), ruedas y tumbada (lean) |
| `client/MotocarroModels` | Modelo del motocarro en dos capas, tren delantero Delta, suspensión y balanceo centrífugo |
| `client/MotocargueroModels` | Modelo del motocarguero en dos capas: carenado y tanque teñibles, mampara con rejilla, platón con barandas y compuerta, y 3 ruedas |
| `client/ChivaModels` | Modelo de la chiva en dos capas (~8 bloques de largo): capó, guardabarros y faldones teñibles, parrilla, parabrisas transparente, 4 bancas, decoración típica, techo azul, capacete de madera, escalera trasera y 4 llantas |
| `client/TwingoModels` | Modelo del Renault Twingo en dos capas (escala `0.625x`): carrocería monovolumen teñible, bómperes bitono con exploradoras, faros ojo de rana, placas `twingo`, calcomanía floral, interior con velocímetro central, volante giratorio y 4 rines de 5 radios |
| `client/ChalupaModels` | Modelo de la Chalupa fluvial en dos capas (escala `0.625x`): casco en V teñible, quilla azul marino, franja roja y blanca, techo rojiblanco con parrilla, carga colombiana y bicicleta, matrícula `RN° 10320643`, 6 asientos de franjas rojiazules, bandera ondeante y motor fuera de borda `YAMAHA` giratorio con hélice activa |
| `client/TaxiModels` | El Twingo con el letrero `TAXI` en el techo; comparte chasis y piezas con `TwingoModels` |
| `client/BusetaModels` | Modelo del autobús urbano en dos capas (escala `1.40x`): carrocería teñible, ventanas translúcidas, letrero de ruta, puerta, barras amarillas y 11 asientos |
| `client/BicicletaModels` | Modelo de la bicicleta en dos capas (escala `0.60x`): cuadro teñible de tubos, cesta, manillar que gira, bielas que ruedan y parrilla |
| `client/EngineSound`, `client/RadioSound` | Los dos bucles del motor (ralentí y marcha), que siguen al vehículo, y radio espacial 3D |

Para agregar otro vehículo:

1. Un `VehicleTuning` nuevo en `physics/` (o reutilizar uno) y una entrada en `VehicleSpecs` con `VehicleSpec.builder`
   (incluida en `ALL`). La `y` de cada asiento es la parte de arriba del cojín: más baja, el jugador se hunde.
2. Su modelo (`*Models` con las capas `BODY` y `TRIM`) y una entrada en `client/ClientVehicles`.
3. Datos: textura de entidad, textura e `items/*.json` e ítem, receta y claves de `lang/` en los cinco idiomas.
4. Motor y bocina: reutiliza una entrada de `ModSounds` cambiando los tonos (el motocarguero suena más grave que el
   motocarro con los mismos archivos) o agrega otra con sus tres `.ogg` mono y sus entradas en `sounds.json`. Los
   dos del motor deben repetirse sin corte; `VehicleResourcesTest` falla si falta un archivo.

No hace falta tocar `VehiclePhysics`, `MotorVehicleEntity`, `ModVehicles` ni `GarageClient`. `ClientVehicles` falla al
arrancar si falta la entrada de algún vehículo.

Las texturas y los iconos del taxi, el autobús y la bicicleta salen de `python3 tools/build_city_vehicles.py`. Un vehículo
sin motor lleva `.motorized(false)`.

Para agregar una mejora: una entrada **al final** de `VehicleUpgrade` (el orden es el bit que se sincroniza), su efecto en `UpgradeSet`, su icono y receta en `tools/build_upgrades.py` y sus textos en `lang/`.

Reglas del modelo: las piezas solo se tocan, nunca se solapan con caras en el mismo plano (si no, parpadean). Todo lo
que no son ruedas cuelga de `chassis`, para que la suspensión mueva la carrocería sin mover las ruedas.

### Sonidos

El rodar y el timbre de la bicicleta están sintetizados con `ffmpeg`.
Los motores y las bocinas se generaron con IA (Stable Audio 3 Small SFX, mediante SFX Forge); no son grabaciones. Después
se recortaron y nivelaron, y los motores se cerraron en bucle.

### Pendiente

- La radio no trae música: cada jugador pone sus archivos `.ogg` en `config/garage/radio/` (se crea al arrancar y se relee al pulsar `R`). Cada jugador oye **su** carpeta, y la pista se elige por número: para oír lo mismo que el conductor hay que tener los mismos archivos con los mismos nombres; si falta el archivo de esa posición no suena nada. Los `.ogg` mono suenan en 3D (alcance en `radioRange`); los estéreo suenan sin posición.
