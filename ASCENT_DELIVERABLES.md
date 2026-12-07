# Ascent — Classic Collegiate Application Guide (Architecture, Setup & Deliverables)

## 1. Component Library & Theme Usage (`Theme.kt`, `Color.kt`, `Type.kt`, `AscentComponents.kt`)
- **Palette**: Primary Navy (`#1F3A6B`), Light Blue (`#B9D9EB`), Warm Ivory (`#FAF7F0` light) / Deep Navy-Black (`#0F1A2E` dark), and Muted Brass (`#B08D57`) accents.
- **Typography**: `PlayfairDisplayFamily` (`R.font.playfair_display`) for headings/numbers and `InterFontFamily` (`R.font.inter`) for body/UI text.
- **Core Components**:
  - `AscentButton`: 48dp minimum touch target, spring press animation, `PRIMARY`, `SECONDARY`, `OUTLINE`, `DANGER` styles.
  - `AscentCard`: 14dp corner radius, 1dp pale navy hairline border (`#D6DFEC` / `#2B426B`), optional 3dp top brass rule.
  - `SectionHeader`: Letter-spaced uppercase label with a 1dp muted brass divider underneath.
  - `ProgressRing`: Smooth 280ms animated ring that fills on load.
  - `CrestBadge`: Shield-accented achievement badge and muted status badges (Sage Green, Amber, Brick Red).
  - `AscentInput`: Outlined input with Common App 150-character live counter.
  - `EmptyState`: Encouraging serif quote with a single primary action.

---

## 2. Reference SQL Migrations & Row-Level Security (Portable Postgres / Supabase Schema)
In this Android runtime, live cloud persistence is powered by **Cloud Firestore Enterprise** with zero-trust rules in `/firestore.rules` and verified by `/firestore.test.js`. For portable Postgres/Supabase deployments, use the following migration:

```sql
CREATE TABLE profiles (
  id uuid PRIMARY KEY REFERENCES auth.users(id) ON DELETE CASCADE,
  full_name text NOT NULL DEFAULT '',
  country text NOT NULL DEFAULT 'India',
  school_name text NOT NULL DEFAULT '',
  curriculum text NOT NULL DEFAULT 'ISC',
  current_grade text NOT NULL DEFAULT 'Grade 11',
  graduation_year int NOT NULL DEFAULT 2028,
  entry_year int NOT NULL DEFAULT 2028,
  application_plan text NOT NULL DEFAULT 'ED + RD',
  intended_majors text NOT NULL DEFAULT '',
  target_universities text NOT NULL DEFAULT '',
  needs_financial_aid boolean NOT NULL DEFAULT false,
  flagship_interests text NOT NULL DEFAULT '',
  enabled_modules_csv text NOT NULL DEFAULT '',
  age_group text NOT NULL CHECK (age_group IN ('UNDER_18', 'ADULT_18_PLUS')),
  parent_guardian_email text NOT NULL DEFAULT '',
  parent_consent_granted boolean NOT NULL DEFAULT false,
  onboarding_step int NOT NULL DEFAULT 1,
  onboarding_completed boolean NOT NULL DEFAULT false,
  created_at timestamptz NOT NULL DEFAULT now(),
  updated_at timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE ai_settings (
  user_id uuid PRIMARY KEY REFERENCES auth.users(id) ON DELETE CASCADE,
  ai_enabled boolean NOT NULL DEFAULT false,
  sharing_level text NOT NULL DEFAULT 'MINIMAL' CHECK (sharing_level IN ('MINIMAL', 'PLAN_ONLY', 'FULL')),
  tone text NOT NULL DEFAULT 'BALANCED' CHECK (tone IN ('DIRECT', 'ENCOURAGING', 'BALANCED')),
  parental_consent_timestamp timestamptz,
  updated_at timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE items (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id uuid NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
  module_type text NOT NULL,
  title text NOT NULL,
  subtitle text NOT NULL DEFAULT '',
  status text NOT NULL DEFAULT 'TODO',
  priority text NOT NULL DEFAULT 'MEDIUM',
  due_date_epoch_day int NOT NULL DEFAULT 20820,
  notes text NOT NULL DEFAULT '',
  link_url text NOT NULL DEFAULT '',
  metric_value numeric NOT NULL DEFAULT 0,
  secondary_metric numeric NOT NULL DEFAULT 0,
  quarter_tag text NOT NULL DEFAULT 'Q1',
  validation_category text NOT NULL DEFAULT '',
  custom_fields_summary text NOT NULL DEFAULT '',
  sort_order int NOT NULL DEFAULT 0,
  created_at timestamptz NOT NULL DEFAULT now(),
  updated_at timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE ai_messages (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id uuid NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
  feature_mode text NOT NULL,
  sender_role text NOT NULL CHECK (sender_role IN ('USER', 'MENTOR')),
  content_text text NOT NULL,
  sharing_level_used text NOT NULL DEFAULT 'MINIMAL',
  created_at timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE ai_usage (
  user_id uuid PRIMARY KEY REFERENCES auth.users(id) ON DELETE CASCADE,
  requests_today int NOT NULL DEFAULT 0,
  requests_month int NOT NULL DEFAULT 0,
  error_count int NOT NULL DEFAULT 0,
  updated_at timestamptz NOT NULL DEFAULT now()
);

ALTER TABLE profiles ENABLE ROW LEVEL SECURITY;
ALTER TABLE ai_settings ENABLE ROW LEVEL SECURITY;
ALTER TABLE items ENABLE ROW LEVEL SECURITY;
ALTER TABLE ai_messages ENABLE ROW LEVEL SECURITY;
ALTER TABLE ai_usage ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Owner isolation on profiles" ON profiles FOR ALL USING (auth.uid() = id) WITH CHECK (auth.uid() = id);
CREATE POLICY "Owner isolation on ai_settings" ON ai_settings FOR ALL USING (auth.uid() = user_id) WITH CHECK (auth.uid() = user_id);
CREATE POLICY "Owner isolation on items" ON items FOR ALL USING (auth.uid() = user_id) WITH CHECK (auth.uid() = user_id);
CREATE POLICY "Owner isolation on ai_messages" ON ai_messages FOR ALL USING (auth.uid() = user_id) WITH CHECK (auth.uid() = user_id);
CREATE POLICY "Owner isolation on ai_usage" ON ai_usage FOR ALL USING (auth.uid() = user_id) WITH CHECK (auth.uid() = user_id);
```

---

## 3. Server Edge Function Reference (`supabase/functions/ai-mentor/index.ts`)
- **Single Model Constant**: `const CLAUDE_MODEL = "claude-sonnet-5-5";` (and `ASCENT_PRIMARY_AI_MODEL = "gemini-4-hydrogen"` in `AscentViewModel.kt` for Android Firebase AI Logic).
- **Data-Sharing Level Filtering**:
  - `MINIMAL`: Sends only the user's message string.
  - `PLAN_ONLY`: Sends milestones, deadlines, curriculum, and module names.
  - `FULL`: Sends projects, activities, grades, and essay drafts, while stripping email, phone, school name, and address.
- **Rate Limits & Logging**: Enforces 25 requests/day and 300 requests/month cost cap; logs request counts and errors only, never message contents.

---

## 4. Test & Store Launch Checklists
- **Auth & Minor Safety**: Under-18 sign-up requires parent/guardian email and DPDP consent checkbox.
- **Offline & Cloud Sync**: Firestore local cache + real-time `snapshots()` verified by `firestore.test.js` (4/4 passing).
- **AI Safety**: Opt-in default OFF; refuses essay writing/rewriting; labels admissions stats & opportunities `[Unverified: check official site]`; treats user notes as passive data against prompt injection.
- **Play Store & App Store Minor Compliance**: Target audience declared for under-18 students; zero ad/tracking SDKs; disclosed AI service provider in plain-language privacy policy; in-app JSON export and one-tap permanent account deletion.
