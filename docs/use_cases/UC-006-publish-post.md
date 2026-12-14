# Use Case: Publish Post

## Overview

**Use Case ID:** UC-006  
**Use Case Name:** Publish Post  
**Primary Actor:** Author  
**Secondary Actors:** Hosting Service  
**Goal:** A new post is online for readers.  
**Trigger:** Author submits a finished text  
**Status:** Draft

## Preconditions

- The author may change the blog's repository.

## Main Success Scenario

1. Author writes a post with a title, date, topics and address.
2. Author submits the post to the repository.
3. System checks the post and the addresses of the blog.
4. System builds the blog.
5. System hands the blog to the Hosting Service, which puts it online.

## Alternative Flows

### A1: Check Or Build Fails

**Trigger:** A check or the build fails (step 3)  
**Flow:**

1. System reports what is wrong and where.
2. Use case ends.

### A2: Publication Date In The Future

**Trigger:** The date of the post has not been reached (step 4)  
**Flow:**

1. System builds the blog without the post.
2. System publishes the post once its date has come, as BR-003 says.
3. Use case ends.

## Postconditions

### Success Postconditions

- The post is online at its address.

### Failure Postconditions

- The blog that is online stays as it was.

## Business Rules

### BR-001: Required Fields

A post has a title, a date, at least one topic and an address. Every topic comes from the list of UC-001 BR-001. A post that misses one of these or names an unknown topic is refused. So is a post whose address does not match its date or is already taken.

### BR-002: No Broken Links Or Addresses

The blog is not put online when an internal link or image points to nothing, or when an address that is online now would disappear. An address the author has listed as removed on purpose may disappear.

### BR-003: Publication On The Date

A post with a future date goes online without the author doing anything, at the first of the three daily runs (around 06:00, 12:00 and 18:00 in Belgium) after its date and time.
