# Use Case: Give Analytics Consent

## Overview

**Use Case ID:** UC-005  
**Use Case Name:** Give Analytics Consent  
**Primary Actor:** Reader  
**Secondary Actors:** Analytics Provider  
**Goal:** The reader decides whether visits are measured.  
**Trigger:** Reader opens a page without having decided, or asks for the cookie settings  
**Status:** Draft

## Preconditions

- _None — anyone can decide at any time._

## Main Success Scenario

1. System asks for consent.
2. Reader accepts.
3. System remembers the choice.
4. System starts measuring the visit with the Analytics Provider.

## Alternative Flows

### A1: Decline

**Trigger:** Reader declines (step 2)  
**Flow:**

1. System remembers the choice.
2. System measures nothing from the next page on.
3. Use case ends.

### A2: Choice Cannot Be Remembered

**Trigger:** The browser does not allow the choice to be kept (step 3)  
**Flow:**

1. System applies the choice to the current page and asks again on the next one.
2. Use case ends.

## Postconditions

### Success Postconditions

- The choice is kept in the reader's browser, when the browser allows it.

### Failure Postconditions

- Nothing is measured without consent.

## Business Rules

### BR-001: Nothing Before Consent

Nothing of the Analytics Provider is loaded before the reader accepts.

### BR-002: The Question Is Never In The Way

The question for consent is the first thing a keyboard or screen reader reaches, and it never covers the part of the page that has focus.
