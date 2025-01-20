# VoteVision: Dutch Election Results Viewer

## Description
VoteVision is a web application designed to provide detailed insights into Dutch election results. Users can explore results, view information about political parties and candidates, and participate in discussions about elections. The platform ensures a safe environment for discussions by banning users who violate the community guidelines.

## Badges
- ![Build Status](https://img.shields.io/badge/build-passing-brightgreen)
- ![License](https://img.shields.io/badge/license-MIT-blue)
- ![Platform](https://img.shields.io/badge/platform-Render-orange)

## Visuals
### Network Diagram
![Network diagram.png](documentation/Network%20diagram.png)![Network diagram.png](../documentation/Network%20diagram.png)

### Login Sequence Diagram
![Login sequence diagram.png](documentation/Login%20sequence%20diagram.png)![Login sequence diagram.png](../documentation/Login%20sequence%20diagram.png)

## Installation
### Requirements
- Node.js (for the frontend)
- Java 17+ (for the backend)
- MySQL database

### Steps
1. Clone the repository:
   ```bash
   git clone https://gitlab.com/student-projecten/2024-2025/s3e-R201-Team-5.git
   ```
2. Navigate to the backend folder and build the Spring Boot application:
   ```bash
   cd backend-java
   mvn clean install
   ```
3. Start the backend server:
   ```bash
   java -jar backend-java-0.0.1-SNAPSHOT.jar
   ```
4. Navigate to the frontend folder and install dependencies:
   ```bash
   cd frontend-vue
   npm install
   ```
5. Start the frontend server:
   ```bash
   npm run dev
   ```

## Usage
### Features
- **Election Results**: View Dutch election results by region, party, and candidate.
- **Discussion Forum**: Participate in discussions about elections and share opinions.
- **User Management**: Ensure community guidelines by reporting inappropriate users.

### Demo
Visit the live application:
- Frontend: [https://frontend-vue-172v.onrender.com](https://frontend-vue-172v.onrender.com)
- Backend API: [https://backend-java-1qgh.onrender.com](https://backend-java-1qgh.onrender.com)

### Example
1. Navigate to the homepage to explore election results.
2. Log in or register to join discussions.
3. Post comments or replies on topics of interest.

## Support
For support, reach out via the GitLab issue tracker or email the project maintainer at support@votevision.com.

## Roadmap
### Upcoming Features
- Enhanced data visualizations.
- Real time discussion updates.
- Mobile application support.

## Contributing
### Guidelines
1. Fork the repository.
2. Create a new branch:
   ```bash
   git checkout -b feature-name
   ```
3. Commit your changes and push:
   ```bash
   git commit -m "Add new feature"
   git push origin feature-name
   ```
4. Create a pull request.

### Testing
- Backend:
  ```bash
  mvn test
  ```
- Frontend:
  ```bash
  npx cypress open
  npm run test
  ```

## Authors and Acknowledgments
- Developed by Matin , David , Ibtisam and Tess.

## License
This project is licensed under the MIT License.

## Project Status
Active: The project is under continuous development with plans for new features and improvements.

## Environment Variables
### Backend
- `SPRING_PROFILES_ACTIVE`: `production`

### Frontend
- `VUE_APP_API_URL`: `https://ewa-be-app-production-production.server.app`

### Ports
- Frontend: `localhost:3000`
- Backend: `localhost:8081`

