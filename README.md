# ISST-Grupo16-Belleza
# Pedro de la Torre,Mario Gómez,Aitana Cuadra,Gador Gómez,Luis Barros

## 1.Despliegue de la aplicación
    
    -Asegurate de tener instalado JDK(JAVA SE DEVELOPMENT KIT), Maven con el PATH añadido al sistema ,y la extension en Visual Studio Code: Extension Pack for Java  (que incluye 7 extensiones)
    -Abre la consola y sitúate en el directorio glowapp:Mi caso ISST-Grupo16-Belleza\glowapp
            cd ISST-Grupo16-Belleza\glowapp
    -Escribir el comando para inicializar Spring Boot: mvn spring-boot:run
    -Acceder a través del navegador web escribiendo en la barra de búsqueda:
            http://localhost:8080
    -También podemos acceder a la base de datos H2 escribiendo en la barra de búsqueda:
            http://localhost:8080/h2-console
            JDBC URL: jdbc:h2:file:./data/glowappdb
            User Name: sa
        
## 2.Comandos Github
 # Descargar los últimos cambios de la rama remota y combinarlos automáticamente 
        git pull origin nombreRama
 # Añadir todos los cambios
        git add .
 # Confirmar cambios con un mensaje
        git commit -m "Tu mensaje aquí"
 
 # Enviar los cambios a una rama remota
        git push origin nombreRama


 # Crear nueva rama y cambiar a ella
        git checkout -b nombreRama

 # Cambiar a una rama existente
        git checkout main

 # Combinar cambios de otra rama (desde main, por ejemplo)
        git merge nombreRama

