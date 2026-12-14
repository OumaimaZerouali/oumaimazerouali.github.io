# Use Case: Browse Posts

## Overview

**Use Case ID:** UC-001  
**Use Case Name:** Browse Posts  
**Primary Actor:** Reader  
**Goal:** The reader finds a post to read.  
**Trigger:** Reader opens the home page  
**Status:** Draft

## Preconditions

- At least one post is published.

## Main Success Scenario

1. Reader asks for the home page.
2. System shows a cover with the newest post and the two published before it, followed by the list of published posts, newest first, each with its number, topics, title and date.
3. Reader chooses a topic.
4. System shows the first page of posts that have that topic.
5. Reader chooses a post, which starts UC-002.

## Alternative Flows

### A1: Read Without Choosing A Topic

**Trigger:** Reader wants a post that is already listed (step 3)  
**Flow:**

1. Use case continues at step 5.

### A2: More Than One Page

**Trigger:** Reader asks for another page of the list (step 5)  
**Flow:**

1. System shows the posts of that page for the chosen topic.
2. Use case continues at step 5.

### A3: Return From A Post

**Trigger:** Reader comes back to the list after reading a post (step 5)  
**Flow:**

1. System shows the list with the topic and page the reader had chosen.
2. Use case continues at step 5.

## Postconditions

### Success Postconditions

- The chosen post is shown to the reader.

### Failure Postconditions

- _None — the use case changes no data._

## Business Rules

### BR-001: Topics

A post has one topic and may have a second one, both from: Java, Security, Frontend, Werk, Groei, Team, JCast, Leven. Choosing either one shows the post. Filters are offered in that order.

### BR-002: Empty Topics

A topic without published posts is not offered as a filter.

### BR-003: Future Posts

A post dated in the future is not published: it is not listed, and it has no page.

### BR-004: Dutch Only

The blog and all its posts are in Dutch.

### BR-005: Post Number

Posts are numbered by date: the oldest published post is 01 and every newer post has the next number.

### BR-006: Seven Posts Per Page

The list shows at most seven posts per page. Page numbers are shown only when there is more than one page. Choosing a topic starts at page 1.

### BR-007: Without Scripts

A reader whose browser runs no scripts sees all published posts in one list.

### BR-008: Old Page Addresses

The former addresses /nl/, /posts/, /nl/posts/, /about/ and /nl/about/ lead to the home page.

### BR-009: Old Podcast Address

The former addresses /podcast/ and /nl/podcast/ lead to jcast.dev.

### BR-010: Accessible Pages

The home page meets WCAG 2.2 level AA: it works with a keyboard, a screen reader, high contrast and a screen 320 pixels wide. The blog is not put online with a failure an automatic check can find.

### BR-011: A Wrong Address Leads Back

A reader who asks for a page that does not exist sees a page in the style of the blog, with the newest post and a way to all posts.

### BR-012: Found And Shared

The home page tells search engines and social networks what the blog is and who writes it: a title of at most 60 characters, a description, an image to show when the address is shared, and the profiles of the author. The home page does not jump while its pictures load.
