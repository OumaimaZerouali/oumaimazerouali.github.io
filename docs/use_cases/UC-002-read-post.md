# Use Case: Read Post

## Overview

**Use Case ID:** UC-002  
**Use Case Name:** Read Post  
**Primary Actor:** Reader  
**Secondary Actors:** Comment Service  
**Goal:** The reader reads a post and can react to it.  
**Trigger:** Reader chooses a post or follows a link to it  
**Status:** Draft

## Preconditions

- The post is published.

## Main Success Scenario

1. Reader asks for the post.
2. System shows the number, topics, date, reading time and title of the post.
3. System offers a table of contents of the section headings.
4. System shows the text with its images.
5. System offers to suggest a change to the text.
6. System offers to show the comments.
7. System offers the next older post.

## Alternative Flows

### A1: Short Post

**Trigger:** The post has fewer than three section headings (step 3)  
**Flow:**

1. System shows no table of contents.
2. Use case continues at step 4.

### A2: Read Comments

**Trigger:** Reader asks for the comments (step 6)  
**Flow:**

1. System shows the comments kept by the Comment Service.
2. Use case continues at step 7.

### A3: Comments Unavailable

**Trigger:** The Comment Service does not answer a request for the comments (step 6)  
**Flow:**

1. System says that the comments cannot be reached and offers to try again.
2. Use case continues at step 7.

### A4: Oldest Post

**Trigger:** There is no older post (step 7)  
**Flow:**

1. System offers no next post.
2. Use case ends.

## Postconditions

### Success Postconditions

- The reader has the full text of the post.

### Failure Postconditions

- _None — the use case changes no data._

## Business Rules

### BR-001: Reading Time

The reading time is the number of words divided by 200, rounded down, and at least one minute. Code examples do not count.

### BR-002: Next Post

The next post is the one published just before the current one.

### BR-003: Stable Address

A post lives at /nl/YYYY/MM/DD/slug/. A published address never stops working: when a post moves, the old address leads to the new one. The former English address of a post that stays leads to the Dutch post.

### BR-004: Image Size

A reader receives an image no larger than the screen needs, at most 1600 pixels wide and 300 kilobytes. The blog is not put online with a larger one.

### BR-005: Comments On Request

Nothing of the Comment Service is loaded before the reader asks for the comments.

### BR-006: Accessible Posts

Every post meets WCAG 2.2 level AA. Images have a text that says what they show, links in running text are recognisable without colour, and code that scrolls can be scrolled with a keyboard. The blog is not put online with a failure an automatic check can find.

### BR-007: Found And Shared

Every post tells search engines and social networks what it is about: its own description of at most 160 characters, its image, its title, its author and its publication date. A description written with the post is used as it is; without one the start of the text is used, after any opening quote.
