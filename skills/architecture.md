# System Architecture

Data Sources:
- Football-Data API
- API-Football
- Understat
- FBref

Flow:

Data APIs
   ↓
Ingestion Service
   ↓
PostgreSQL
   ↓
Feature Engine
   ↓
ML Training
   ↓
Prediction Service
   ↓
React Dashboard

Backend:
Spring Boot

Frontend:
React + Material UI

ML:
Python + XGBoost

Storage:
PostgreSQL