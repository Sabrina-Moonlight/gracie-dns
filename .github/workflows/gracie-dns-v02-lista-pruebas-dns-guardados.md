# Lista — gracie-DNS (v02)

## Proyecto
- App Android (Kotlin, Jetpack Compose, Material 3 Expressive). Paquete `com.eyalm.adns`. Código en `app/src/main/java/com/eyalm/adns/`.
- UI: `ui/screens/settings/` (pantallas de ajustes), `ui/components/` (filas segmentadas en `SegmentedSettingRows.kt`, `ExpressiveIcon.kt`, `dialogs/BaseDialog.kt`), `ui/components/settings/` (`ProviderSelection.kt`, `LoadingError.kt`, `SettingsStateCards.kt`), tema en `ui/theme/` (`settingsLabel` = título de sección).
- Datos de proveedores: `data/provider/` (`SavedCustomDnsStore.kt` guarda DNS personalizados en SharedPreferences `adns_settings`). ControlD: `data/controld/` y `ControlDLoginActivity.kt`.
- Textos: `res/values/strings.xml` (inglés) y `res/values-es/strings.xml`. Los textos de ControlD solo existen en inglés y español.
- Workflows: `.github/workflows/` (`sort_uploads.yml`, `release.yml`, `unzip.yml`). Los edita ella a mano.
- No hay compilador Kotlin en mi entorno: solo se verifica leyendo y con comprobaciones de texto.

## Hecho
- **v01 `gracie-dns-v01-fix-estetica-controld.zip`** + `sort_uploads.yml` suelto:
  - Sort Uploads omite las listas (`gracie-*-lista-*.md` y `PLAN_GRACIE.md`), sueltas o dentro de un ZIP: no se colocan, no se tocan, no dan error. Probado ejecutando el script real en un repo de prueba (ZIP + listas; solo listas; control con archivo desconocido que sí avisa).
  - DNS guardados: ahora es una sección nativa (título `settingsLabel`, filas segmentadas con `ExpressiveIcon`, icono de borrar con confirmación `DestructiveConfirmationDialog`, igual que Wi-Fi). Antes usaba `titleMedium` y borraba al instante.
  - Pantalla de ControlD: campo de token con icono y ojo (como el login de NextDNS), carga con indicador ondulado, error con tarjeta y botón Reintentar, lista vacía con tarjeta, filtros con `ToggleSettingRow`, títulos de sección nativos, separación de 4 dp entre filas, icono en «Cerrar sesión».
  - Fila de ControlD en Proveedores: ya no va arriba con «(Recomendado)». Va después de los proveedores, antes de «Personalizado». NextDNS recupera su «(Recomendado)».
  - Extras de alrededores: (1) al elegir un dispositivo de ControlD se guarda su nombre en DNS guardados (antes no se pasaba); (2) al volver de ControlD la lista guardada se recarga; (3) con un dispositivo de ControlD en uso ya no aparecen dos radios marcados (ControlD y Personalizado); (4) el desplazamiento al elegir «Personalizado» ahora va a esa fila y no al final de la lista guardada; (5) los nombres ya no se leen del disco en cada pintado; (6) añadido texto en español de «Conectado. Toca para elegir un dispositivo.»; (7) quitado el texto sin uso `controld_checking`.

- **v02 `gracie-dns-v02-chore-pruebas-dns-guardados.zip`**: las reglas de DNS guardados salen a `SavedCustomDnsList.kt` (puro, sin Android) con 5 tests en `SavedCustomDnsListTest.kt`; `SavedCustomDnsStore.kt` solo lee/escribe y guarda en el mismo formato de antes (los DNS ya guardados siguen). Cambio menor: ahora un nombre se guarda recortado y un nombre en blanco no borra el anterior (igual que antes).

## Pendiente
- Nada de lo pedido. Solo queda que ella compile y pruebe v01 y v02 (ver Verificación).

## Hallazgos (no tocados)
- `ProviderSelection.kt` y `WifiRulesScreen.kt`: el campo de texto usa esquinas de 12 dp y el login de NextDNS 16 dp. Es una inconsistencia original de la app; no la cambié.
- Los textos de ControlD no tienen traducción en los otros ~40 idiomas (caen al inglés).
- ControlD vive como pieza aparte (no está en `DnsProviderCatalog`). Integrarlo ahí sería un cambio grande; no lo hice.
- Las listas `.md` que ella sube se quedan en `0-sort-uploads/` (el bot las omite y no las borra). Si se acumulan, se pueden borrar a mano.

## Decisiones y suposiciones
- Número de entrega: empecé en v01 porque no me dijo el último. `APP` = `dns` por el proyecto `gracie-DNS`.
- «Omitir» las listas = dejarlas donde están, sin error y sin mover nada.
- Delete de DNS guardado reutiliza textos ya existentes (`remove`, `remove_list_item_confirmation`, `remove_item`).

## Verificación
- Hecho: script de Sort Uploads ejecutado de verdad (ver arriba); YAML válido; XML de textos válido; llaves y paréntesis balanceados; todos los `R.string.*` usados existen; imports revisados; ZIP abierto con `unzip -l`.
- v02: llaves balanceadas y lógica rastreada a mano contra cada test; no pude ejecutar los tests.
- No verificado (sin compilador ni teléfono): que compile y cómo se ve.
- Debe probar ella: compilar; abrir Ajustes > Proveedores; ver la sección de DNS guardados, tocar un guardado (se selecciona), tocar la papelera (pide confirmar); abrir ControlD, probar token mal puesto, token bueno, lista de dispositivos, editar filtros.

## Para retomar
- Archivos tocados: `ControlDLoginActivity.kt`, `ProvidersScreen.kt`, `ProviderSelection.kt`, `SettingsStateCards.kt` (nuevo: `SettingsSectionLabel`, `EmptyStateCard`, `ErrorStateCard`), `SavedCustomDnsStore.kt` (nuevo `SavedCustomDns` y `entries()`), strings en/es, `.github/workflows/sort_uploads.yml`.
- Si falla la compilación, lo más probable: `Icons.AutoMirrored.Filled.Logout` / `Icons.Default.Dns` / `FilterList` (iconos extendidos) o un `@OptIn` de API experimental en `ControlDLoginActivity.kt`.
- `ProvidersScreen.customRowIndex = 2 + catalog.providers.size + 1` depende de que ControlD siga siendo una fila entre los proveedores y «Personalizado».
- Si algo falla en v02: revisar `read()` en `SavedCustomDnsStore.kt` (usa `return@runCatching`).
- Siguiente paso: esperar resultado de la compilación de ella.
