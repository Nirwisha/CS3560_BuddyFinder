# Buddy Finder

## Project Context
Buddy Finder is designed to help students find classmates 
with similar academic interests. The application allows users 
to search for classmates, find study resources related to a
subject, and send simulated connection requests. The application 
uses predefined fictional student profiles.

## Architecture
It is implemented in Java using Spring Boot, and consists of two
independent running services that communicate through RabbitMQ.
It separates classmate matching and connection notifications. The user
will interact with a webpage implemented using HTML, CSS, and JavaScript.
The interferface communicates with the existing REST API, so all user
actions can be done through the web page.

| Component | Responsibility | Port |
|---|---|---|
| Classmate Service | Student profiles, matching, study resources, and publishing connection requests | 8081 |
| Notification Service | Receives connection requests and displays notifications | 8082 |
| RabbitMQ | Transfers connection request events between services | 5672 |
| Open Library | External public API for retrieving study resources | HTTPS |

## Functional Requirements
- Allow the user to search for classmates by subject or name.
- Retrieve a study resource using an external public API.
- Allow the user to send a simulated connection request.
- Notify the selected classmate through the notification service.
- Handle invalid student IDs and external API failures.

## Predefined Student Profiles
| ID | Name | Subject |
|---|---|---|
| S-1 | Alex | Computer Science |
| S-2 | Jordan | Computer Science |
| S-3 | Sam | Mathematics |
| S-4 | Taylor | Biology |
| S-5 | Casey | Mathematics |

## Use Cases
| ID | Use Case | Primary Actor | Supporting Actor |
|---|---|---|---|
| UC-1 | Find Classmates | User | None |
| UC-2 | Find Study Resource | User | Open Library |
| UC-3 | Send Connection Request | User | RabbitMQ |
| UC-4 | Notify Classmate | System (triggered by UC-3) | RabbitMQ |

### UML Use Case Diagram
![Use Case Diagram](diagrams/use-case.png)

### UC-1: Find Classmates
**Actor:** User.

**Supporting Actor:** None.

**Precondition:** Student profiles are predefined.

**Main Flow:**
1. User requests to find classmates by subject or name.
2. System selects the appropriate matching strategy.
3. System searches the predefined student profiles.
4. System returns the matching classmates.

**Alternate Flows:**
- 2a. User selects an invalid matching type: reject with
  INVALID_MATCH_TYPE.
- 3a. No matching classmates are found: return an empty list.

**Postcondition:** Matching classmates are returned to the user.

### UC-2: Find Study Resource
**Actor:** User.

**Supporting Actor:** Open Library.

**Precondition:** A valid subject is provided.

**Main Flow:**
1. User requests a study resource for a subject.
2. System checks whether a resource is already cached.
3. If no cached resource exists, system requests a resource
   from Open Library.
4. System retrieves and returns a relevant book.

**Alternate Flows:**
- 2a. A cached resource exists: return the cached resource.
- 3a. Open Library is unavailable: reject with
  UPSTREAM_UNAVAILABLE.
- 4a. No resource is found: reject with RESOURCE_NOT_FOUND.

**Postcondition:** A relevant study resource is returned
if available.

### UC-3: Send Connection Request
**Actor:** User.

**Supporting Actor:** RabbitMQ.

**Precondition:** The selected classmate exists in the
predefined student profiles.

**Main Flow:**
1. User requests to connect with a classmate.
2. System validates the selected student ID.
3. System creates a connection request event.
4. System publishes the event to RabbitMQ.
5. System confirms that the connection request was accepted.

**Alternate Flows:**

- 2a. Student ID does not exist: reject with STUDENT_NOT_FOUND.
- 4a. RabbitMQ is unavailable: reject with BROKER_UNAVAILABLE.

**Postcondition:** The connection request is published to
RabbitMQ for processing by the notification service.

### UC-4: Notify Classmate
**Actor:** System (triggered by UC-3).

**Supporting Actor:** RabbitMQ.

**Precondition:** A connection request event has been published.

**Main Flow:**
1. Notification Service receives the connection request event.
2. System notifies its registered observers.
3. System displays a simulated connection notification.

**Postcondition:** The connection request has been processed
and a notification is displayed.

## Acceptance Criteria
| ID | Given | When | Then |
|---|---|---|---|
| AC-1 | Alex and Jordan study Computer Science | User searches by Computer Science | Alex and Jordan returned, HTTP 200 |
| AC-2 | Alex is in the student list | User searches by name Alex | Alex returned, HTTP 200 |
| AC-3 | No students study Chemistry | User searches by Chemistry | Empty list, HTTP 200 |
| AC-4 | Open Library is available | User requests a Computer Science resource | Book title returned, HTTP 200 |
| AC-5 | A resource is cached | User requests the same subject again | Cached resource returned, no additional API call |
| AC-6 | Open Library is unavailable | User requests an uncached resource | Error UPSTREAM_UNAVAILABLE, HTTP 502 |
| AC-7 | Student ID 1 exists | User sends a connection request | Event published, HTTP 202, notification displayed |
| AC-8 | Student ID 99 does not exist | User sends a connection request | Error STUDENT_NOT_FOUND, HTTP 404, nothing published |
| AC-9 | RabbitMQ is unavailable | User sends a valid connection request | Error BROKER_UNAVAILABLE, HTTP 503 |

## Design Patterns
| Pattern | Where it appears | Design reason |
|---|---|---|
| Strategy | MatchingStrategy and its two implementations | Allows different matching methods without changing the search logic |
| Factory | MatchingStrategyFactory | Creates matching strategies in one place |
| Adapter | OpenLibraryAdapter | Separates external API communication from application logic |
| Facade | ClassmateService | Provides a simple interface for application operations |
| Builder | ConnectionRequestBuilder | Simplifies the creation of connection request events |
| Observer | ConnectionObserver and NotificationObserver | Separates notification behavior from event processing |
| Proxy | CachedResourceProxy | Avoids repeated external API calls for the same subject |

## UML Class Diagram
![Class Diagram](diagrams/class-diagram.png)

## REST API
| Method | Endpoint | Description |
|---|---|---|
| GET | /api/classmates?type=subject&query=Computer Science | Find classmates by subject |
| GET | /api/classmates?type=name&query=Alex | Find classmates by name |
| GET | /api/resources?subject=Computer Science | Find a study resource |
| POST | /api/connections/1 | Send a connection request |

## External Public API
Open Library Search API

Base URL:

    https://openlibrary.org/search.json

Example request:

    https://openlibrary.org/search.json?q=computer+science&limit=1

The OpenLibraryAdapter retrieves a book title from the
external API and converts the response into a StudyResource
object.

CachedResourceProxy stores successful resource responses
in memory to prevent repeated external API calls.

## Message Broker
RabbitMQ is used to communicate between the Classmate Service
and Notification Service.

Queue:

    classmate.connections

The Classmate Service publishes a connection request event
to the queue. The Notification Service consumes the event
and displays a simulated notification.

### Example Connection Request Event
```json
{
    "requestId": "example-request-id",
    "studentId": "S-1",
    "studentName": "Alex",
    "subject": "Computer Science"
}
```

## UML Sequence Diagram
![Sequence Diagram](diagrams/sequence-diagram.png)

## Refactoring
The initial AI-generated code was refactored according to Clean Code.

| **Before** | **After** | **Benefit** |
|---|---|---|
| Subject validation inside ClassmateService | Moved validation into StudentCatalog | Separates class responsibilities |
| Multiple operations inside findResource() | Extracted smaller methods | Makes each operation easier to understand and maintain |
| Publishing and confirmation logic combined with error handling | Extracted publishAndWaitForConfirmation() | Separates publishing operations from error handling |
| Observer notification inside process() | Extracted notifyObservers() | Makes notification logic easier to understand |
| Ambiguous variable and method names | Added more descriptive names | Clarity |
| Inconsistent formatting | Consistent braces, spacing, and indentation | Makes the code easier to read, navigate, and review. |

## Testing
JUnit 5 was used to implement unit tests and acceptance tests.

### Unit Tests
Classmate Service:
- ClassmateServiceTest
- RabbitConnectionPublisherTest
- OpenLibraryAdapterTest
- CachedResourceProxyTest
- ConnectionRequestBuilderTest
- SubjectMatchingStrategyTest
- StudentCatalogTest
- NameMatchingStrategyTest
- MatchingStrategyFactoryTest

Notification Service:
- NotificationServiceTest
- NotificationObserverTest
- ConnectionConsumerTest