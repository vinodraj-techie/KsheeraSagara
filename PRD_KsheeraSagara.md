# Product Requirements Document (PRD)

## Project: Ksheera Sagara (ಕ್ಷೀರ ಸಾಗರ)
### Dairy Financial Management Android Application

---

| Field | Details |
|---|---|
| **Document Version** | 1.0 |
| **Date** | May 17, 2026 |
| **Platform** | Android (Mobile Application) |
| **Package Name** | `com.example.ksheerasagara` |
| **Language** | Kannada / English (Bilingual) |
| **Status** | Development Complete |

---

## Table of Contents

1. [Project Overview](#1-project-overview)
2. [Problem Statement](#2-problem-statement)
3. [Project Objectives](#3-project-objectives)
4. [Stakeholders](#4-stakeholders)
5. [Scope](#5-scope)
6. [Functional Requirements](#6-functional-requirements)
7. [Non-Functional Requirements](#7-non-functional-requirements)
8. [Data Model & Database Design](#8-data-model--database-design)
9. [Technology Stack](#9-technology-stack)
10. [Application Architecture](#10-application-architecture)
11. [Navigation Structure](#11-navigation-structure)
12. [UI/UX Requirements](#12-uiux-requirements)
13. [Constraints & Assumptions](#13-constraints--assumptions)
14. [Future Enhancements](#14-future-enhancements)

---

## 1. Project Overview

**Ksheera Sagara** (Kannada: ಕ್ಷೀರ ಸಾಗರ, meaning "Ocean of Milk") is a financial management Android application designed specifically for dairy farmers. The application enables farmers to digitally record and monitor daily milk income, categorized farm expenses, and individual cow performance — replacing traditional paper-based ledgers with a smart, data-driven alternative.

The app provides real-time profit/loss visibility, monthly financial summaries, expense breakdowns via pie charts, and actionable farm management insights — all accessible offline on an Android smartphone.

---

## 2. Problem Statement

Indian dairy farmers, particularly small and medium-scale operators, face critical challenges in financial management:

- **No financial visibility**: Farmers typically maintain manual registers to record milk sales and expenses. Calculating monthly profit or loss requires tedious manual summation.
- **No per-cow tracking**: Farmers cannot easily identify which cows are profitable and which are draining resources.
- **Reactive decision-making**: Without expense breakdowns or trend data, cost-cutting measures are guesswork rather than data-driven.
- **Language barriers**: Most financial tools are available only in English, making them inaccessible to rural, Kannada-speaking farmers.
- **No internet dependency for farm data**: Farm areas often have poor connectivity, requiring a fully offline-capable solution.

---

## 3. Project Objectives

| # | Objective |
|---|---|
| 1 | Enable daily recording of milk sales (income) with per-cow, per-session tracking |
| 2 | Enable categorized expense tracking (Fodder, Medical, Labor, Electricity, Other) |
| 3 | Display real-time monthly profit/loss on a visual dashboard |
| 4 | Provide per-cow production and income analytics |
| 5 | Generate shareable monthly financial summary reports |
| 6 | Deliver actionable insights based on expense-to-income ratios |
| 7 | Operate fully offline without any internet connectivity requirement |
| 8 | Provide a bilingual (Kannada + English) interface |

---

## 4. Stakeholders

| Stakeholder | Role | Interest |
|---|---|---|
| **Dairy Farmers** | Primary End Users | Track income, expenses, and profitability |
| **Farm Managers** | Secondary Users | Oversee herd performance and financial health |
| **Developer / Student** | Developer | Build and maintain the application |
| **Academic Institution** | Project Evaluator | Assess the technical implementation and innovation |

---

## 5. Scope

### 5.1 In Scope
- User registration and local session management (Room DB)
- Milk income logging per cow, per session (Morning / Evening)
- Categorized expense logging
- Dashboard with monthly financial KPIs
- Cow management (add, edit, deactivate)
- Monthly financial summary with expense breakdown and pie chart
- Actionable farm insights engine
- Share monthly report functionality

### 5.2 Out of Scope
- Cloud sync or remote backup
- Multi-user / farm collaboration features
- PDF export of reports
- SMS / WhatsApp integration for report sharing
- Cattle health records / veterinary module
- Market price feed integration

---

## 6. Functional Requirements

### 6.1 Dashboard Screen

**Route:** `dashboard`

| Req ID | Requirement | Priority |
|---|---|---|
| FR-D01 | Display current month's **Total Income** (₹) from milk sales | Must Have |
| FR-D02 | Display current month's **Total Expenses** (₹) across all categories | Must Have |
| FR-D03 | Display **Net Profit / Loss** (₹) with visual profit/loss indicator (green/red) | Must Have |
| FR-D04 | Display **Total Milk Produced** (in liters) for the month | Must Have |
| FR-D05 | Display **Profit per Liter** (₹/L) metric | Must Have |
| FR-D06 | Show **expense pie chart** broken down by category (Fodder, Medical, Labor, Electricity, Other) | Must Have |
| FR-D07 | Allow **month/year selection** via a date picker dialog | Must Have |
| FR-D08 | Show a **cost-saving tip** when fodder costs exceed 50% of income | Should Have |
| FR-D09 | Animate financial health banner with gradient (green = profit, red = loss) | Should Have |

---

### 6.2 Income Log Screen

**Route:** `income`

| Req ID | Requirement | Priority |
|---|---|---|
| FR-I01 | Allow farmers to **add a new milk entry** with: Date, Cow, Session (Morning/Evening), Liters, Fat %, SNF %, Rate per Liter | Must Have |
| FR-I02 | Auto-calculate **Total Income** = Liters × Rate per Liter on entry | Must Have |
| FR-I03 | Display a scrollable **list of all past income entries** sorted by date (newest first) | Must Have |
| FR-I04 | Allow **editing** of existing milk entries | Must Have |
| FR-I05 | Allow **deletion** of milk entries with confirmation | Must Have |
| FR-I06 | Filter entries by **date range** | Should Have |
| FR-I07 | Link milk entry to a specific **cow** from the cow register | Must Have |
| FR-I08 | Support **optional notes** field for each entry | Could Have |
| FR-I09 | Show **monthly income total** at top of screen | Should Have |

---

### 6.3 Expense Log Screen

**Route:** `expenses`

| Req ID | Requirement | Priority |
|---|---|---|
| FR-E01 | Allow farmers to **add an expense** with: Date, Category, Amount (₹), Description | Must Have |
| FR-E02 | Support **5 expense categories**: Fodder, Medical, Labor, Electricity, Other | Must Have |
| FR-E03 | Display all expenses in a **scrollable list** sorted by date (newest first) | Must Have |
| FR-E04 | Allow **editing** of existing expense entries | Must Have |
| FR-E05 | Allow **deletion** of expense entries with confirmation | Must Have |
| FR-E06 | Filter expenses by **date range** | Should Have |
| FR-E07 | Show **monthly expense total** at top of screen | Should Have |
| FR-E08 | Color-code expenses by category for quick visual identification | Could Have |

---

### 6.4 Cows Screen

**Route:** `cows`

| Req ID | Requirement | Priority |
|---|---|---|
| FR-C01 | Display list of all **active cows** registered on the farm | Must Have |
| FR-C02 | Allow **adding a new cow** with: Name, Breed, Tag Number | Must Have |
| FR-C03 | Allow **editing** cow details (name, breed, tag number) | Must Have |
| FR-C04 | Allow **deactivating** a cow (soft delete — marks `isActive = false`) | Must Have |
| FR-C05 | Show **per-cow income** for the current/selected month | Should Have |
| FR-C06 | Show **per-cow milk production** (liters) for the month | Should Have |
| FR-C07 | Allow toggling between **active and all cows** view | Could Have |
| FR-C08 | Display cow **tag number** and **breed** in the list item | Should Have |

---

### 6.5 Monthly Summary Screen

**Route:** `summary`

| Req ID | Requirement | Priority |
|---|---|---|
| FR-S01 | Display a **financial health badge** (Profitable / Loss Month) for selected month | Must Have |
| FR-S02 | Display **Financial Overview** table: Total Milk Income, Total Expenses, Milk Produced, Profit per Liter | Must Have |
| FR-S03 | Display **Expense Breakdown** table with category-wise amounts, percentage share, and progress bars | Must Have |
| FR-S04 | Display **Expense Pie Chart** for visual breakdown | Must Have |
| FR-S05 | Display **Actionable Insights** based on financial ratios | Must Have |
| FR-S06 | Provide a **"Share Monthly Report"** button | Should Have |
| FR-S07 | Insights engine rules: | Must Have |
| | — Loss month → prompt to reduce highest expense category | |
| | — Fodder > 50% of expenses → recommend home fodder cultivation | |
| | — Medical > 20% of expenses → recommend preventive vaccination schedule | |
| | — Profit/liter between -₹5 and ₹5 → suggest rate negotiation or breed improvement | |
| | — Profit/liter > ₹15 → recommend herd expansion | |
| | — Profitable month → recommend reinvesting 20% into fodder quality | |

---

## 7. Non-Functional Requirements

### 7.1 Performance
| Req ID | Requirement |
|---|---|
| NFR-P01 | App must launch in under 2 seconds on mid-range Android devices |
| NFR-P02 | All database queries must return within 500ms |
| NFR-P03 | UI must maintain 60fps scrolling performance |

### 7.2 Usability
| Req ID | Requirement |
|---|---|
| NFR-U01 | The app must be usable by farmers with minimal smartphone literacy |
| NFR-U02 | All currency values must be displayed in Indian Rupees (₹) |
| NFR-U03 | App title/header must display in Kannada script (ಕ್ಷೀರ ಸಾಗರ) |
| NFR-U04 | Bottom navigation must provide access to all 5 major screens |

### 7.3 Reliability & Data Safety
| Req ID | Requirement |
|---|---|
| NFR-R01 | All data must persist locally using Room Database |
| NFR-R02 | App must function fully offline — no internet connection required |
| NFR-R03 | Soft-delete for cows must preserve associated milk entry history |

### 7.4 Compatibility
| Req ID | Requirement |
|---|---|
| NFR-C01 | Minimum Android SDK: API 26 (Android 8.0 Oreo) |
| NFR-C02 | Target Android SDK: API 35 (Android 15) |
| NFR-C03 | Must support edge-to-edge display on modern Android devices |

### 7.5 Security
| Req ID | Requirement |
|---|---|
| NFR-SEC01 | All data stored locally; no cloud transmission of farm financial data |
| NFR-SEC02 | Room DB file stored in app-private storage |

---

## 8. Data Model & Database Design

**Database Name:** `ksheera_sagara.db`  
**ORM:** Room (v1, no schema export)

### 8.1 Entity: `Cow`
**Table:** `cows`

| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | Long | PK, Auto-increment | Unique cow identifier |
| `name` | String | NOT NULL | Cow's name |
| `breed` | String | Default: `""` | Breed (e.g., HF, Jersey, Gir) |
| `tagNumber` | String | Default: `""` | Farm tag/ear tag number |
| `isActive` | Boolean | Default: `true` | Soft-delete flag |
| `createdAt` | Long | Default: now | Record creation timestamp |

### 8.2 Entity: `MilkEntry`
**Table:** `milk_entries`

| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | Long | PK, Auto-increment | Unique entry ID |
| `cowId` | Long? | FK → `cows.id`, SET NULL on delete | Associated cow |
| `date` | Long | NOT NULL | Date (epoch millis) |
| `session` | String | Default: `"Morning"` | Morning / Evening |
| `liters` | Double | NOT NULL | Milk quantity in liters |
| `fatPercent` | Double | NOT NULL | Fat percentage |
| `snfPercent` | Double | Default: `0.0` | SNF percentage |
| `ratePerLiter` | Double | NOT NULL | Price per liter (₹) |
| `totalIncome` | Double | Computed: liters × rate | Total income for this entry |
| `notes` | String | Default: `""` | Optional notes |

### 8.3 Entity: `Expense`
**Table:** `expenses`

| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | Long | PK, Auto-increment | Unique expense ID |
| `date` | Long | NOT NULL | Date of expense (epoch millis) |
| `category` | ExpenseCategory (Enum) | NOT NULL | FODDER / MEDICAL / LABOR / ELECTRICITY / OTHER |
| `amount` | Double | NOT NULL | Expense amount (₹) |
| `description` | String | Default: `""` | Optional description |
| `createdAt` | Long | Default: now | Record creation timestamp |

---

## 9. Technology Stack

| Layer | Technology |
|---|---|
| **Language** | Kotlin |
| **UI Framework** | Jetpack Compose + Material 3 |
| **Database** | Room (SQLite) |
| **Architecture** | MVVM |
| **State Management** | StateFlow + collectAsState() |
| **Navigation** | Jetpack Navigation Compose |
| **Concurrency** | Kotlin Coroutines + Flow |
| **Build System** | Gradle Kotlin DSL (`.kts`) |
| **Min SDK** | API 26 (Android 8.0) |
| **Target SDK** | API 35 (Android 15) |

---

## 10. Application Architecture

The application follows **MVVM (Model-View-ViewModel)** clean architecture:

```
┌─────────────────────────────────────────────────┐
│                   UI Layer                        │
│  Composable Screens (Jetpack Compose + Material3) │
│  DashboardScreen │ IncomeLogScreen │ ExpenseLog   │
│  CowsScreen      │ SummaryScreen                  │
└─────────────────┬───────────────────────────────┘
                  │ observes StateFlow
┌─────────────────▼───────────────────────────────┐
│               ViewModel Layer                     │
│  DashboardViewModel │ IncomeViewModel            │
│  ExpenseViewModel   │ CowsViewModel              │
└─────────────────┬───────────────────────────────┘
                  │ calls suspend functions / Flow
┌─────────────────▼───────────────────────────────┐
│              Repository Layer                     │
│              DairyRepository                      │
└─────────────────┬───────────────────────────────┘
                  │ queries
┌─────────────────▼───────────────────────────────┐
│               Data Layer                          │
│  Room Database (AppDatabase)                      │
│  CowDao │ MilkEntryDao │ ExpenseDao              │
│  Entities: Cow │ MilkEntry │ Expense             │
└─────────────────────────────────────────────────┘
```

---

## 11. Navigation Structure

| Screen | Route | Icon | Start Destination |
|---|---|---|---|
| Dashboard | `dashboard` | Dashboard | ✅ Yes |
| Income Log | `income` | WaterDrop | No |
| Expense Log | `expenses` | Receipt | No |
| Cows | `cows` | Pets | No |
| Monthly Summary | `summary` | Summarize | No |

**Navigation Behavior:**
- `popUpTo(startDestination)` with `saveState = true` on all tab switches
- `launchSingleTop = true` prevents duplicate back stack entries
- Fade in/out transition animations between all screens

---

## 12. UI/UX Requirements

### 12.1 Design Theme
- **Mode:** Dark theme
- **Primary Background:** Deep dark forest green (`#0D1B0F`)
- **Card Background:** Dark card (`#1A2510`)
- **Accent Colors:** Teal (`#40E0D0`) + Light Green (`#69F0AE`)
- **Profit Indicator:** `#00C853` (green)
- **Loss Indicator:** `#FF1744` (red)

### 12.2 Category Color Coding
| Category | Color |
|---|---|
| Fodder | Amber / Orange |
| Medical | Red / Pink |
| Labor | Purple / Indigo |
| Electricity | Teal |
| Other | Grey |

### 12.3 Visualizations
- **Pie Chart:** Custom Canvas-drawn (Compose `Canvas`) for expense breakdown
- **Progress Bars:** `LinearProgressIndicator` for category share in Summary
- **Financial Health Banner:** Dynamic gradient (green profit / red loss)

---

## 13. Constraints & Assumptions

### Constraints
- The app is **offline-only**; no backend server or cloud sync is implemented
- Supports a **single farmer / single farm** profile
- No PDF generation is implemented in v1.0

### Assumptions
- Farmer has Android 8.0+ device
- Milk is measured and sold in **liters**
- Currency is **Indian Rupees (₹)**
- Sessions are **Morning** and **Evening**
- Fat % and SNF % come from dairy cooperative lactometer readings

---

## 14. Future Enhancements

| Priority | Enhancement |
|---|---|
| High | PDF export of monthly report |
| High | WhatsApp / SMS sharing |
| High | Cloud backup (Firebase / Google Drive) |
| Medium | Multi-farm / multi-user support |
| Medium | Cattle health records (vaccination, treatment history) |
| Medium | Market price feed for milk rates |
| Medium | Monthly trend charts (6–12 months) |
| Low | Daily entry reminder notifications |
| Low | Multi-language support (Hindi, Telugu, Tamil) |
| Low | Home screen widget for profit/loss |

---

*Document prepared for the KsheeraSagara Android Application*  
*Dairy Financial Management System | Version 1.0 | May 2026*
