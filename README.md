# Marketing Automation Platform

Task ID: JV-CRM-004 | Student Code: DAS-JV-CRM-004 | Data Alcott Systems - Free Java Full Stack Internship Online

Task link: https://www.freeinternships.in/java-full-stack-internship/free-java-full-stack-internship-virtual-marketing-automation-jv-crm-004.php

A mini HubSpot/Mailchimp: email campaigns, lead scoring, customer segmentation, workflows and analytics.

## Features
- Login / register (Spring Security, BCrypt) with roles ADMIN, MARKETING, USER
- Contact management: add, search, CSV import / export, activity timeline
- Customer segments with automatic rules (score, new, engaged, company, status) or manual members
- Email template builder with live preview and placeholders ({{firstName}} ...)
- Email campaigns: draft, schedule, send now, pause / resume, A/B subject test
- Open / click / conversion tracking (pixel + links), unsubscribe link
- Lead scoring: rules in database, HOT / WARM / COLD levels, nightly score decay
- Automated workflows: WHEN event DO action (add score, add to segment, send email, set status)
- Analytics dashboard (Chart.js), campaign CSV report, admin dashboard

## Lead scoring logic
1. Each event type has a rule (`lead_scoring_rules`): points = score_value x weight.
2. EMAIL_OPENED +5, EMAIL_CLICKED +10, PAGE_VISIT +8, FORM_SUBMIT +25, UNSUBSCRIBED -30 (editable by admin).
3. New contact: PROFILE_COMPANY +10, PROFILE_PHONE +5.
4. Score is limited to 0-100. HOT >= 80, WARM >= 50, COLD below (`application.properties`).
5. No activity for 30 days: -5 every night.

## Tech stack
Java 17, Spring Boot 4, Spring Data JPA / Hibernate, Spring Security, Thymeleaf, MySQL 8, Spring Mail, Chart.js, Maven

## Setup
1. Install Java 17 and MySQL 8
2. Create the database (tables are created automatically on first run):
   ```sql
   CREATE DATABASE marketing_automation_db CHARACTER SET utf8mb4;
   ```
   or import `marketing_automation_db.sql` (export it from MySQL Workbench after the first run)
3. Put your MySQL username / password in `src/main/resources/application.properties`
4. Email (optional): edit `src/main/resources/application-local.properties` (not uploaded to Git) with your Gmail and App Password.
   Emails are only simulated by default. For real sending set `app.campaign.simulate=false` there.
5. Run `MarketingApplication` or `mvn spring-boot:run`, open http://localhost:8080

## Demo logins (created automatically)
| Role | Email | Password |
|---|---|---|
| ADMIN | admin@marketing.com | Admin@123 |
| MARKETING | marketing@marketing.com | Marketing@123 |
| USER (read only) | user@marketing.com | User@123 |

## Database tables
users, contacts, segments, segment_members, campaigns, campaign_stats, email_templates, workflows, lead_scoring_rules, tracking_events
## Internship Task Link
https://www.freeinternships.in/java-full-stack-internship/free-java-full-stack-internship-virtual-marketing-automation-jv-crm-004.php
