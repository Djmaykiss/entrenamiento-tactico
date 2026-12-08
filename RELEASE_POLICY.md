# Reglas de publicación

- main: producción. No incorporar cambios de producto sin aprobación explícita de Michael Pérez.
- develop: implementación; testing: candidato para revisión. Usar ramas separadas y PR, no fusionar a main antes de aprobación.
- Las compilaciones de prueba se descargan desde Actions (requieren cuenta con acceso); no crear releases públicos de prueba. El repositorio público no es un entorno confidencial.
- Para web, descargar el artefacto y ejecutar `python -m http.server 8000 --directory web` desde su carpeta raíz; abrir http://localhost:8000/entrenar.html. Para Windows y Streaming probar los ejecutables independientes; para Android probar el APK de depuración. Mantener protecciones de seguridad activadas.
- Validar funciones existentes, diseño, tamaño de burbuja, finalización y captura de streaming (solo edición independiente). Registrar resultados y aprobación antes de publicar.
- Publicar manualmente los binarios aprobados; la web de producción se despliega desde main. Conservar versiones anteriores. No activar monetización ni publicar en tiendas sin autorización.
