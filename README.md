# Batter Auto

Aplicación compañera para mejorar Android Auto en un **Xiaomi 17T Pro** con HyperOS 4.

Google dibuja la interfaz de Android Auto. Una app normal no puede sustituir ese diseño, forzar 60 fps ni redirigir el botón del volante. Esta app hace lo que sí es posible sin root:

- Elegir un estilo visual y aplicarlo como fondo del teléfono, para que el coche lo muestre.
- Diagnosticar si HyperOS está limitando Android Auto, Maps, Waze o Servicios de Google Play.
- Abrir los ajustes de batería, inicio automático, Android Auto y Gemini.

## Estilos incluidos

- Predeterminado
- Nothing OS
- Google Pixel
- iPhone
- HyperOS 4

Son fondos y vistas previas inspiradas en esos sistemas. El menú, la barra y Maps de Android Auto siguen siendo de Google.

Para ver el fondo en el coche:

1. En Batter Auto, elige un estilo y pulsa **Usar este estilo**.
2. Conecta Android Auto.
3. En la pantalla del coche, abre Ajustes y activa **Usar el fondo del teléfono en Android Auto**.

## Rendimiento

En este Xiaomi, Maps y Waze suelen ir a tirones por restricciones de HyperOS o por un vídeo demasiado pesado hacia el coche. La app revisa si las apps clave tienen la batería sin restricciones y te lleva a los ajustes.

También conviene:

- Dejar Android Auto, Maps, Waze y Servicios de Google Play en **Sin restricciones**.
- Activar el inicio automático.
- Probar cable USB si el Android Auto inalámbrico va inestable.
- Bajar la resolución de vídeo en los ajustes de desarrollador de Android Auto si la pantalla del coche va justa.

## Gemini en el botón de voz

El botón del coche abre el asistente digital del teléfono. Para que salga Gemini:

1. Instala la app Gemini.
2. En HyperOS: Ajustes → Google → Todos los servicios → Búsqueda, Asistente y voz → Asistente de Google → Asistentes digitales de Google → **Gemini**.
3. Comprueba que la app de asistencia predeterminada es Google.
4. Conecta el coche y mantén pulsado el botón de voz.

## Instalar

El APK listo para instalar está en la raíz del proyecto: `BatterAuto.apk`.

En el Xiaomi:

1. Copia `BatterAuto.apk` al teléfono.
2. Permite instalar apps de orígenes desconocidos para el explorador de archivos.
3. Abre Batter Auto y concede el cambio de fondo si Android lo pide.

## Compilar

Necesitas Android Studio o el SDK de Android, y JDK 17 o superior.

```bash
./gradlew assembleDebug
cp app/build/outputs/apk/debug/app-debug.apk BatterAuto.apk
```

## Límites

- No requiere root.
- No modifica el APK de Android Auto.
- No garantiza 60 fps: eso depende también de la pantalla y del sistema del coche.
- Si Gemini no está disponible para tu cuenta o idioma, Android Auto seguirá usando el Asistente de Google.
