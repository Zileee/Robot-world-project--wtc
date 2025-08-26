# Makefile contains scripts to run processes for the robot world CI/CD pipeline

# Test process ensures that the build undergoes comprehensive dynamic testing —
# unit testing and regression testing
test: unit-test

# Rules to run unit test for the individual units of the project source code
unit-test:
	@mvn test -Dtest="!za.co.wethinkcode.toyworld.acceptanceTest.**"

acceptance-test:
	@cp ./libs/reference-server-0.2.3.jar ./Server.jar
	@mvn test -Dtest="za.co.wethinkcode.toyworld.acceptanceTest.**"
	@mvn clean package -DskipTests
	@find ./target -name "toyworld*.jar" -exec cp {} Server.jar \;
	@mvn test -Dtest="za.co.wethinkcode.toyworld.acceptanceTest.**"

package: package-client package-server

package-client:
	@echo "Packaging program client..."
	@sed -i 's|<mainClass>.*<\/mainClass>|<mainClass>za.co.wethinkcode.toyworld.client.Main<\/mainClass>|' pom.xml && mvn clean package -DskipTests
	@find ./target -name "*jar-with-dependencies.jar" -exec cp {} Client.jar \;
	@echo "Done!!!"

package-server:
	@echo "Packaging program server..."
	@sed -i 's|<mainClass>.*<\/mainClass>|<mainClass>za.co.wethinkcode.toyworld.server.RunServer<\/mainClass>|' pom.xml && mvn clean package -DskipTests
	@find ./target -name "*jar-with-dependencies.jar" -exec cp {} Server.jar \;
	@echo "Done!!!"


IMAGE_TAG ?= latest
IMAGE_REPO ?= robot-world-server

image:
	@echo "Build container image from Dockerfile..."
	@docker build -t $(IMAGE_REPO):$(IMAGE_TAG) .
	@echo "Done!!"
	@echo "Run \`docker run --rm -it -p 5000:5000 $(IMAGE_REPO):$(IMAGE_TAG) -p 5000 -s 4\`"