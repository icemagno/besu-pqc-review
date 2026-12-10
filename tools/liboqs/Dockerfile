# Toolchain PQC: compila liboqs (C) e o binding liboqs-java (JNI).
# Produz /out/liboqs-java.jar (dependencia de compilacao) e
# /out/native/*.so (bibliotecas nativas usadas nos testes).
FROM ubuntu:24.04

ARG LIBOQS_VERSION=0.15.0
ARG LIBOQS_JAVA_VERSION=0.3.0

RUN apt-get update && apt-get install -y --no-install-recommends \
      build-essential cmake ninja-build git ca-certificates libssl-dev \
      openjdk-17-jdk-headless maven python3 \
    && rm -rf /var/lib/apt/lists/*

WORKDIR /src
RUN git clone --depth 1 --branch ${LIBOQS_VERSION} https://github.com/open-quantum-safe/liboqs.git \
 && cmake -S liboqs -B liboqs/build -GNinja -DBUILD_SHARED_LIBS=ON -DOQS_BUILD_ONLY_LIB=ON \
      -DCMAKE_INSTALL_PREFIX=/usr/local \
 && cmake --build liboqs/build && cmake --install liboqs/build && ldconfig

RUN git clone --depth 1 --branch ${LIBOQS_JAVA_VERSION} https://github.com/open-quantum-safe/liboqs-java.git
ENV JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64
WORKDIR /src/liboqs-java
RUN mvn -B -q package -P linux -Dliboqs.include.dir=/usr/local/include -Dliboqs.lib.dir=/usr/local/lib -DskipTests

RUN mkdir -p /out/native \
 && cp target/liboqs-java.jar /out/liboqs-java.jar \
 && cp target/classes/liboqs-jni.so /out/native/ 2>/dev/null || true \
 && cp /usr/local/lib/liboqs.so* /out/native/
