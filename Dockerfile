# 使用 JDK 17 基础镜像（slim 版更省空间）
FROM openjdk:17-slim
# 将 target 目录下的 jar 包复制到容器
ADD ./mall-tiny-1.0.0-SNAPSHOT.jar /mall-tiny-1.0.0-SNAPSHOT.jar
# 声明服务端口
EXPOSE 8080
# 启动命令
ENTRYPOINT ["java", "-jar", "/mall-tiny-1.0.0-SNAPSHOT.jar"]
MAINTAINER macrozheng
