# Diagrami ER – ScholarFlow

```mermaid
erDiagram
    USERS {
        bigint id PK
        string full_name
        string email UK
        string password_hash
        boolean enabled
    }

    ROLES {
        bigint id PK
        string name UK
    }

    USER_ROLES {
        bigint user_id PK, FK
        bigint role_id PK, FK
    }

    STUDENT_PROFILES {
        bigint id PK
        bigint user_id FK, UK
        string student_number UK
        string faculty
        string study_program
        decimal average_grade
    }

    SCHOLARSHIPS {
        bigint id PK
        bigint created_by FK
        string title
        string description
        decimal amount
        int quota
        timestamp start_date
        timestamp deadline
        string status
        timestamp published_at
    }

    CRITERIA {
        bigint id PK
        bigint scholarship_id FK
        string name
        string description
        decimal max_points
    }

    APPLICATIONS {
        bigint id PK
        bigint student_profile_id FK
        bigint scholarship_id FK
        timestamp submitted_at
        string status
    }

    DOCUMENTS {
        bigint id PK
        bigint application_id FK
        string original_name
        string storage_key UK
        string content_type
        timestamp uploaded_at
    }

    EVALUATIONS {
        bigint id PK
        bigint application_id FK, UK
        bigint evaluator_id FK
        decimal total_score
        string status
        string comments
        timestamp evaluated_at
    }

    CRITERION_SCORES {
        bigint id PK
        bigint evaluation_id FK
        bigint criterion_id FK
        decimal points
    }

    USERS ||--o{ USER_ROLES : ka
    ROLES ||--o{ USER_ROLES : caktohet
    USERS ||--o| STUDENT_PROFILES : posedon
    USERS ||--o{ SCHOLARSHIPS : krijon
    STUDENT_PROFILES ||--o{ APPLICATIONS : dorezon
    SCHOLARSHIPS ||--o{ APPLICATIONS : pranon
    SCHOLARSHIPS ||--o{ CRITERIA : percakton
    APPLICATIONS ||--o{ DOCUMENTS : permban
    APPLICATIONS ||--o| EVALUATIONS : vleresohet
    USERS ||--o{ EVALUATIONS : shqyrton
    EVALUATIONS ||--o{ CRITERION_SCORES : permban
    CRITERIA ||--o{ CRITERION_SCORES : percakton
```

## Kufizimet e integritetit

- Emaili i përdoruesit duhet të jetë unik.
- Një student mund të aplikojë vetëm një herë
  për të njëjtën bursë.
- Çdo aplikim ka maksimumi një vlerësim.
- Çdo kriter vlerësohet vetëm një herë për vlerësim.
- Pikët nuk mund të jenë negative ose mbi maksimumin.
- Kuota dhe shuma e bursës duhet të jenë pozitive.
- Afati duhet të jetë pas datës së fillimit.
- Rezultatet publikohen pas përfundimit të shqyrtimit.