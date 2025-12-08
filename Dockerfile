FROM dhub.rnd.lanit.ru/gradle:jdk21 as build
WORKDIR /app
COPY build.gradle settings.gradle init.gradle ./
COPY src ./src
RUN gradle dependencies
RUN gradle clean build -x test

FROM dhub.rnd.lanit.ru/amazoncorretto:21-alpine
WORKDIR /app
COPY --from=build /app/build/libs/vpn-server-0.0.1-SNAPSHOT.jar app.jar
ENTRYPOINT ["java", "-agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=*:5005", "-Djava.security.egd=file:/dev/./urandom", "-jar", "app.jar" ]

