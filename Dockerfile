FROM maven:3.8.2-jdk-11-slim

RUN apt-get update && apt-get install -y make git

COPY . /usr/app/

WORKDIR /usr/app
RUN chmod +x /usr/app/entrypoint.sh

EXPOSE 5000

# docker run --rm -it -p 5001:5000 robot-world-server:1.0.0 -p 5000 -s 4
ENTRYPOINT ["/usr/app/entrypoint.sh"]