# El dominio detecta los productos promocionables leyendo anotaciones en tiempo de ejecución.
-keepattributes RuntimeVisibleAnnotations,AnnotationDefault
-keep class cl.duoc.pizzeriaapp.data.** { *; }
-keep class cl.duoc.pizzeriaapp.utils.** { *; }
# Room, WorkManager y DataStore aportan sus propias reglas.
