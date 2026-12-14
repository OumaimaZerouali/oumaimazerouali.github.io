# Use Case: Follow The Feed

## Overview

**Use Case ID:** UC-007  
**Use Case Name:** Follow The Feed  
**Primary Actor:** Feed Reader  
**Goal:** The feed reader learns about new posts.  
**Trigger:** Feed reader asks for the feed  
**Status:** Draft

## Preconditions

- _None — the feed is public._

## Main Success Scenario

1. Feed reader asks for the feed.
2. System returns all published posts, newest first, each with its title, address, date and summary.

## Alternative Flows

_None — no step can fail or branch._

## Postconditions

### Success Postconditions

- The feed reader has the current list of posts.

### Failure Postconditions

- _None — the use case changes no data._

## Business Rules

### BR-001: Summary

The summary is the start of the text, without code examples, cut at the last whole word within 180 characters, followed by three dots. A text of at most 180 characters is its own summary.
