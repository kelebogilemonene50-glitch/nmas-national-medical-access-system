\# National Medical Access System (NMAS)



\*\*A digital healthcare management platform designed to improve access to public healthcare services in South Africa.\*\*



\## Project Overview



The National Medical Access System (NMAS) is a web-based healthcare management platform developed to address challenges associated with paper-based medical records and delays in accessing patient information across healthcare facilities.



The system aims to support more efficient healthcare service delivery by providing a centralised platform for patient registration, medical records, appointments, consultations and healthcare facility management.



\## Problem Statement



Many public healthcare facilities in South Africa rely on paper-based medical records and disconnected administrative processes. This can result in:



\- Delays in retrieving patient medical records.

\- Difficulty accessing patient information across facilities.

\- Inefficient appointment and queue management.

\- Administrative challenges for healthcare professionals.

\- Limited access to remote healthcare consultations.



NMAS aims to address these challenges through a centralised digital platform.



\## Key Features



\### Patient Management

\- Patient registration and profile management.

\- Centralised patient medical records.

\- Medical document uploads.

\- Patient medical history.



\### Appointment Management

\- Appointment booking.

\- Appointment scheduling and availability management.

\- Follow-up appointment management.



\### Healthcare Professional Management

\- Doctor and healthcare staff registration.

\- Role-based dashboards.

\- Doctor availability and duty management.

\- Patient queue management.



\### Digital Consultations

\- Video consultation functionality.

\- Consultation records.

\- Real-time video call signalling.



\### Pharmacy and Inventory Management

\- Prescription management.

\- Medication inventory tracking.

\- Dispensary management.



\### AI-Powered Assistance

\- AIDEN AI assistant.

\- AI-powered healthcare information support.



\### Administration and Security

\- Role-based access control.

\- Secure authentication.

\- Password reset functionality.

\- Audit logging.

\- Facility administration.

\- System administration.



\## Technologies Used



| Technology | Purpose |

|---|---|

| Java 17 | Backend development |

| Spring Boot 3.3.5 | Application framework |

| Spring Security | Authentication and authorisation |

| Spring Data JPA | Database interaction |

| PostgreSQL 18 | Relational database |

| Thymeleaf | Server-side user interface |

| HTML5 | Web page structure |

| CSS3 | User interface styling |

| JavaScript | Frontend functionality |

| WebSockets | Real-time communication |

| Maven | Dependency and build management |

| Git and GitHub | Version control |



\## System Architecture



NMAS follows a layered application architecture:



1\. \*\*Presentation Layer:\*\* Thymeleaf templates, HTML, CSS and JavaScript.

2\. \*\*Controller Layer:\*\* Handles HTTP requests and application endpoints.

3\. \*\*Service Layer:\*\* Implements application business logic.

4\. \*\*Repository Layer:\*\* Manages database operations through Spring Data JPA.

5\. \*\*Database Layer:\*\* PostgreSQL stores application data.



\## Getting Started



\### Prerequisites



Ensure that you have installed:



\- Java Development Kit (JDK) 17 or later.

\- PostgreSQL 18.

\- Git.

\- A code editor such as Visual Studio Code.



\### Installation



\*\*1. Clone the repository\*\*



```bash

git clone https://github.com/kelebogilemonene50-glitch/nmas-national-medical-access-system.git

```



\*\*2. Navigate into the project directory\*\*



```bash

cd nmas-national-medical-access-system

```



\*\*3. Configure the database\*\*



Create a PostgreSQL database named:



```sql

CREATE DATABASE nmas\_db;

```



\*\*4. Configure environment variables\*\*



Configure the required database credentials and application settings using environment variables.



The application uses the following configuration variables:



\- `DB\_URL`

\- `DB\_USERNAME`

\- `DB\_PASSWORD`

\- `MAIL\_USERNAME`

\- `MAIL\_PASSWORD`

\- `AIDEN\_AI\_API\_KEY`

\- `NMAS\_DEMO\_PASSWORD`

\- `NMAS\_SYSTEM\_ADMIN\_PASSWORD`



Never commit real passwords, API keys or other sensitive credentials to GitHub.



\*\*5. Run the application\*\*



On Windows PowerShell:



```powershell

.\\mvnw.cmd spring-boot:run

```



\*\*6. Access the application\*\*



Open your browser and navigate to:



```text

http://localhost:8080

```



\## Security Considerations



Security is an important part of NMAS. The application incorporates:



\- Spring Security authentication.

\- Role-based access control.

\- Password hashing.

\- CSRF protection.

\- Environment-based configuration for sensitive credentials.

\- Audit logging.



The project is an academic prototype and should not be used with real patient information or in a production healthcare environment without appropriate security, privacy, regulatory and clinical validation.



\## Project Information



| Detail | Description |

|---|---|

| Project | National Medical Access System |

| Abbreviation | NMAS |

| Group | Group 8 – Legends |

| Institution | University of Mpumalanga |

| Degree | Bachelor of Information and Communication Technology |

| Repository | GitHub |



\## Future Improvements



Potential future enhancements include:



\- Integration with additional healthcare facilities.

\- Improved interoperability between healthcare systems.

\- Further AI-assisted healthcare functionality.

\- Enhanced reporting and analytics.

\- Production deployment and security testing.



\## Disclaimer



NMAS is an academic software development project created for educational and demonstration purposes. It is not a certified medical device or a replacement for professional medical advice.

