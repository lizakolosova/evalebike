# Team 3 - eVALeBike

---

##### Team members:
- **Geetika Sethi**
- **Liza Kolosova**
- **Tran Huong Tra**
- **Ervin Lepić**
- **Yiannis Anis Ftiti**

---

## Running the Project

1. Clone the repository (`git clone <repository_url>`)
2. Build the project (`./gradlew build`)
3. Run the application (`./gradlew bootRun`)
4. Access the application at: (`http://localhost:8080/`)



## Deploy project

1. create jar file
   2. Đặt đúng đường dẫn JAVA_HOME đến java 21 ( kiểm tra JAVA_HOME trong file gradlew.bat )

```shell
 ./gradlew build
```

2. build docker images
```shell
docker build -t eva_le_bike:dev -f Dockerfile2 .
```

3. run docker images
```shell
docker run --restart=always eva_le_bike:dev
```

4. push images to docker hub

5. run images on cloud environment

note: Mỗi lần chạy lại docker-compose sẽ tạo ra các container mới, như vậy sẽ làm tốn tài nguyên máy (máy chạy chậm hơn)
chỉ cần chạy docker compose để tạo database một lần 

