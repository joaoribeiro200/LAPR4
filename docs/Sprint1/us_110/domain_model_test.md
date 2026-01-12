# **Domain Model Test Document**
**LAPR4 – Software Engineering Project**

---

## 1. Introduction

This document presents the tests created to validate the domain model of the LAPR4 project. The goal of these tests is to ensure that the business logic encapsulated within the domain entities behaves as expected under a variety of conditions.

---

## 2. Test Cases

### 2.1. US253 Configuration of a drone’s language
* As a Drone Tech, I want to specify in the system the programming language for a given drone model, so that drones of this model can be used in figures/shows.

On the domain model a drone has a drone model and a programming language supported by this model.

---

### 2.2. US 232 Search Figure catalogue
* As CRM Collaborator, I want to search the figure catalogue by category and/or keyword.

On the domain model a figure holds the Category string and a set of Keyword strings. Its purpose is to enable the searching and organization of figures.

---

## 5. Summary

These tests verify the core rules and constraints within the domain model. By covering both successful and edge case scenarios, the tests contribute to a stable and reliable foundation for the system's business logic.

---