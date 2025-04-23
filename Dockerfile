FROM eclipse-temurin:21-jre-alpine
RUN apk add --no-cache python3 && apk add --no-cache py-pip
RUN python -m pip install pandas statsmodels scipy holidays --break-system-packages
RUN mkdir /opt/app
COPY ./target/*.jar /opt/app/app.jar
COPY ./src/main/resources/scripts/prediction-script.py /opt/app/prediction-script.py
#COPY ./src/main/resources/scripts/balance-metrics.csv /opt/app/balance-metrics.csv
CMD ["java", "-jar", "/opt/app/app.jar"]

# ****************** сборка модульной JDK (первая версия) ****************
#FROM eclipse-temurin:17 as packager
#ENV RELEASE=17
#
#WORKDIR /opt/build
#COPY --from=builder /build/target/*.jar ./application.jar
#
#RUN java -Djarmode=layertools -jar application.jar extract
#RUN $JAVA_HOME/bin/jlink \
#         --add-modules `jdeps --ignore-missing-deps -q -recursive --multi-release ${RELEASE} --print-module-deps -cp 'dependencies/BOOT-INF/lib/*' application.jar` \
#         --strip-debug \
#         --no-man-pages \
#         --no-header-files \
#         --compress=2 \
#         --output jdk
#
#FROM debian:buster-slim
#
#ARG BUILD_PATH=/opt/build
#ENV JAVA_HOME=/opt/jdk
#ENV PATH "${JAVA_HOME}/bin:${PATH}"
#
#RUN groupadd --gid 1000 spring-app \
#  && useradd --uid 1000 --gid spring-app --shell /bin/bash --create-home spring-app
#
#USER spring-app:spring-app
#WORKDIR /opt/workspace
#
#COPY --from=packager $BUILD_PATH/jdk $JAVA_HOME
#COPY --from=packager $BUILD_PATH/spring-boot-loader/ ./
#COPY --from=packager $BUILD_PATH/dependencies/ ./
#COPY --from=packager $BUILD_PATH/snapshot-dependencies/ ./
#COPY --from=packager $BUILD_PATH/application/ ./
#
#ENTRYPOINT ["java", "org.springframework.boot.loader.JarLauncher"]
# ***************************************************************

# ****************** сборка модульной JDK (вторая версия) ****************
#FROM alpine:latest as javaPackager
#RUN apk --no-cache add openjdk11-jdk openjdk11-jmods
#ENV JAVA_MINIMAL="/opt/java-minimal"
#RUN /usr/lib/jvm/java-11-openjdk/bin/jlink \
#    --verbose \
#    --add-modules \
#        java.base,java.desktop,java.instrument,java.management,java.prefs,java.rmi,java.scripting,java.security.jgss,java.sql.rowset,jdk.httpserver,jdk.jfr,jdk.net,jdk.unsupported \
#    --compress 2 --strip-debug --no-header-files --no-man-pages \
#    --release-info="add:IMPLEMENTOR=radistao:IMPLEMENTOR_VERSION=radistao_JRE" \
#    --output "$JAVA_MINIMAL"
#
#FROM alpine:latest
#LABEL maintainer="balance-prediction-service"
#ENV JAVA_HOME=/opt/java-minimal
#ENV PATH="$PATH:$JAVA_HOME/bin"
#COPY --from=javaPackager "$JAVA_HOME" "$JAVA_HOME"
#COPY --from=javaBuilder /src/target/*.jar /opt/app/app.jar
#RUN apk update && apk --no-cache add python3 && rm -rf /var/lib/apt/lists/*
#COPY ./src/main/resources/scripts/prediction-script.py /opt/app/prediction-script.py
#EXPOSE 8080
#ENTRYPOINT ["java","-jar","/opt/app/app.jar"]
# ***************************************************************

# *********************** обычная сборка ************************
#FROM bellsoft/liberica-openjdk-alpine-musl:17
#RUN mkdir /opt/app
#COPY --from=builder /build/target/*.jar /opt/app/app.jar
#COPY ./target/*.jar /opt/app/app.jar
#CMD ["java", "-jar", "/opt/app/app.jar"]


# ******************* сборка JAR файла *****************
#FROM eclipse-temurin:21-jdk-alpine AS builder
#WORKDIR /build
#COPY .mvn .mvn
#COPY mvnw .
#COPY pom.xml .
#RUN ./mvnw -B dependency:go-offline
#COPY src src
#RUN ./mvnw package -DskipTests
# ******************************************************

# ******************* создание кастомной JRE *****************
#FROM eclipse-temurin:21-jdk-alpine AS jre
#RUN apk add --no-cache binutils
#RUN $JAVA_HOME/bin/jlink \
#         --verbose \
#         --add-modules ALL-MODULE-PATH \
#         --strip-debug \
#         --no-man-pages \
#         --no-header-files \
#         --compress=2 \
#         --output /customjre
# ************************************************************

#FROM alpine:latest
#ENV JAVA_HOME=/opt/jre
#ENV PATH="${JAVA_HOME}/bin:${PATH}"
#COPY --from=jre /customjre $JAVA_HOME
#RUN mkdir /opt/app
#COPY --from=builder /build/target/*.jar /opt/app/app.jar
#RUN apk --no-cache update && apk --no-cache add python3
#COPY ./src/main/resources/scripts/prediction-script.py /opt/app/prediction-script.py
#WORKDIR /opt/app
#EXPOSE 8080
#ENTRYPOINT [ "/jre/bin/java", "-jar", "/opt/app/app.jar" ]