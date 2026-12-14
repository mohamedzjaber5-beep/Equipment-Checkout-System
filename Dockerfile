FROM eclipse-temurin:17-jdk-jammy AS build
WORKDIR /app
COPY src/ ./src/
RUN javac -encoding UTF-8 -d out src/Equipment.java src/EquipmentLinkedList.java src/EquipmentCheckoutSystem.java src/EquipmentCheckoutHttpServer.java

FROM eclipse-temurin:17-jre-jammy
WORKDIR /app
COPY --from=build /app/out ./out
ENV PORT=8080
EXPOSE 8080
USER 10001
CMD ["java", "-cp", "out", "EquipmentCheckoutHttpServer"]
