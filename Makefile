# Hier erstellt ihr alle Befehle damit die komplette Entwicklungsumgebung, installiert und gestartet werden kann
# Die einzelnen Schrite um die Anwedungen zu starten findet ihr im README.md

test:
	cd ./backend && JAVA_HOME=/usr/lib/jvm/jdk-25.0.5+8 ./mvnw test

clean:
	cd ./backend && rm -rf ./target

docker:
	docker build -t grade-compass-backend:latest ./backend

docker-clean:
	-docker rm -f grade-compass-backend
	-docker compose -f ./backend/compose.yaml down
	-docker rmi grade-compass-backend:latest
