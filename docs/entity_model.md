# Entity Model

The blog has no database. A post is a Markdown file in `content/blog/`; the topics are a fixed list.

## Entity Relationship Diagram

```mermaid
erDiagram
    TOPIC ||--o{ POST : "is the topic of"
    TOPIC |o--o{ POST : "is the second topic of"
```

### POST

A text the author publishes on the blog.

| Attribute   | Description                                  | Data Type | Length/Precision | Validation Rules                  |
|-------------|----------------------------------------------|-----------|------------------|-----------------------------------|
| link        | Address of the post                          | String    | -                | Primary Key                       |
| title       | Title                                        | String    | -                | Not Null                          |
| date        | Publication date                             | DateTime  | -                | Not Null                          |
| topic       | Topic of the post                            | String    | -                | Not Null, Foreign Key (TOPIC.name) |
| extra_topic | Second topic                                 | String    | -                | Optional, Foreign Key (TOPIC.name) |
| image_path  | Image shown when the post is shared          | String    | -                | Optional                          |
| aliases     | Former addresses that lead to this post      | String    | -                | Optional                          |
| body        | Markdown text                                | String    | -                | Not Null                          |

### TOPIC

A subject a reader can filter on.

| Attribute | Description       | Data Type | Length/Precision | Validation Rules |
|-----------|-------------------|-----------|------------------|------------------|
| name      | Name of the topic | String    | -                | Primary Key      |
