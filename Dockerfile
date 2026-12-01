# Etapa 1: compila el WAR con Maven (corren las pruebas unitarias; la de integracion se omite)
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B package

# Etapa 2: Tomcat 9 sirve la aplicacion en la raiz del dominio
FROM tomcat:9.0-jre17-temurin
RUN rm -rf /usr/local/tomcat/webapps/*
COPY --from=build /app/target/creditosBBB-web.war /usr/local/tomcat/webapps/ROOT.war
EXPOSE 8080
# Railway asigna el puerto en $PORT; el puerto de apagado se deshabilita.
# RemoteIpValve toma el HTTPS del proxy de Railway (X-Forwarded-Proto) para que la cookie de sesion sea Secure.
CMD sed -i "s/port=\"8080\"/port=\"${PORT:-8080}\"/; s/<Server port=\"8005\"/<Server port=\"-1\"/; s|</Host>|<Valve className=\"org.apache.catalina.valves.RemoteIpValve\" internalProxies=\".*\" protocolHeader=\"x-forwarded-proto\"/></Host>|" conf/server.xml \
    && exec catalina.sh run
