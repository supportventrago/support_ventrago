FROM eclipse-temurin:21-jre-alpine
RUN apk add --no-cache libfaketime
RUN apk add --no-cache python3 && apk add --no-cache py-pip
RUN python -m pip install pandas statsmodels scipy holidays --break-system-packages
RUN mkdir /opt/app
COPY ./target/*.jar /opt/app/app.jar
COPY src/main/resources/scripts/prediction-script.py /opt/app/prediction-script.py
CMD ["java", "-jar", "/opt/app/app.jar"]