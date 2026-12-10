-- Generated from app/db/models.py by `python -m scripts.manage export-sql`.

-- Do not edit by hand.

BEGIN;

CREATE TABLE destinations (
	id VARCHAR(64) NOT NULL, 
	name TEXT NOT NULL, 
	state TEXT NOT NULL, 
	district TEXT, 
	access_point TEXT, 
	latitude FLOAT, 
	longitude FLOAT, 
	altitude_m INTEGER, 
	altitude_note TEXT, 
	overview TEXT NOT NULL, 
	how_to_reach TEXT, 
	best_months JSONB, 
	monsoon_months JSONB, 
	winter_months JSONB, 
	road_access_note TEXT, 
	network_quality VARCHAR(16) NOT NULL, 
	network_note TEXT, 
	nearest_atm_note TEXT, 
	nearest_fuel_note TEXT, 
	nearest_hospital_note TEXT, 
	emergency_number VARCHAR(16) NOT NULL, 
	status VARCHAR(16) NOT NULL, 
	review_status VARCHAR(32) NOT NULL, 
	seed_version VARCHAR(32) NOT NULL, 
	PRIMARY KEY (id), 
	CHECK (network_quality IN ('good', 'limited', 'none', 'unknown')), 
	CHECK (review_status IN ('approved', 'needs_review', 'needs_confirmation')), 
	CHECK (status IN ('active', 'hidden'))
);

CREATE TABLE sources (
	id VARCHAR(64) NOT NULL, 
	publisher TEXT NOT NULL, 
	title TEXT NOT NULL, 
	url TEXT NOT NULL, 
	source_type VARCHAR(64) NOT NULL, 
	retrieved_at DATE NOT NULL, 
	license_note TEXT, 
	permission_note TEXT, 
	PRIMARY KEY (id)
);

CREATE TABLE users (
	id UUID NOT NULL, 
	email_normalized VARCHAR(320) NOT NULL, 
	password_hash TEXT NOT NULL, 
	created_at TIMESTAMP WITH TIME ZONE NOT NULL, 
	PRIMARY KEY (id), 
	UNIQUE (email_normalized)
);

CREATE TABLE culture_cards (
	id VARCHAR(64) NOT NULL, 
	destination_id VARCHAR(64) NOT NULL, 
	kind VARCHAR(32) NOT NULL, 
	title TEXT NOT NULL, 
	body TEXT NOT NULL, 
	source_id VARCHAR(64) NOT NULL, 
	review_status VARCHAR(32) NOT NULL, 
	reviewed_at DATE, 
	PRIMARY KEY (id), 
	CHECK (review_status IN ('approved', 'needs_review', 'needs_confirmation')), 
	FOREIGN KEY(destination_id) REFERENCES destinations (id) ON DELETE CASCADE, 
	FOREIGN KEY(source_id) REFERENCES sources (id)
);

CREATE INDEX ix_culture_cards_destination_id ON culture_cards (destination_id);

CREATE TABLE destination_fact_sources (
	id SERIAL NOT NULL, 
	destination_id VARCHAR(64) NOT NULL, 
	field_key VARCHAR(64) NOT NULL, 
	source_id VARCHAR(64) NOT NULL, 
	verified_at DATE, 
	review_status VARCHAR(32) NOT NULL, 
	verified_by TEXT, 
	notes TEXT, 
	PRIMARY KEY (id), 
	CHECK (review_status IN ('approved', 'needs_review', 'needs_confirmation')), 
	FOREIGN KEY(destination_id) REFERENCES destinations (id) ON DELETE CASCADE, 
	FOREIGN KEY(source_id) REFERENCES sources (id)
);

CREATE INDEX ix_destination_fact_sources_destination_id ON destination_fact_sources (destination_id);

CREATE TABLE permit_rules (
	id VARCHAR(64) NOT NULL, 
	destination_id VARCHAR(64) NOT NULL, 
	area TEXT, 
	traveller_category VARCHAR(64) NOT NULL, 
	requirement_status VARCHAR(32) NOT NULL, 
	permit_name TEXT, 
	issuing_authority TEXT, 
	documents_summary TEXT, 
	steps_summary TEXT, 
	fee_note TEXT, 
	official_url TEXT, 
	effective_from DATE, 
	effective_to DATE, 
	verified_at DATE, 
	review_status VARCHAR(32) NOT NULL, 
	source_id VARCHAR(64) NOT NULL, 
	notes TEXT, 
	PRIMARY KEY (id), 
	CHECK (requirement_status IN ('required', 'conditional', 'not_required', 'unknown')), 
	CHECK (review_status IN ('approved', 'needs_review', 'needs_confirmation')), 
	FOREIGN KEY(destination_id) REFERENCES destinations (id) ON DELETE CASCADE, 
	FOREIGN KEY(source_id) REFERENCES sources (id)
);

CREATE INDEX ix_permit_rules_destination_id ON permit_rules (destination_id);

CREATE TABLE trips (
	id UUID NOT NULL, 
	user_id UUID NOT NULL, 
	destination_id VARCHAR(64) NOT NULL, 
	start_date DATE NOT NULL, 
	end_date DATE NOT NULL, 
	budget_inr INTEGER NOT NULL, 
	group_type VARCHAR(32) NOT NULL, 
	pace VARCHAR(32) NOT NULL, 
	interests JSONB NOT NULL, 
	traveller_category VARCHAR(64) NOT NULL, 
	summary TEXT NOT NULL, 
	estimated_budget_inr INTEGER, 
	warnings JSONB NOT NULL, 
	generated_by VARCHAR(64) NOT NULL, 
	created_at TIMESTAMP WITH TIME ZONE NOT NULL, 
	updated_at TIMESTAMP WITH TIME ZONE NOT NULL, 
	PRIMARY KEY (id), 
	CONSTRAINT ck_trip_dates CHECK (end_date >= start_date), 
	CONSTRAINT ck_trip_budget CHECK (budget_inr > 0), 
	FOREIGN KEY(user_id) REFERENCES users (id) ON DELETE CASCADE, 
	FOREIGN KEY(destination_id) REFERENCES destinations (id)
);

CREATE INDEX ix_trips_destination_id ON trips (destination_id);

CREATE INDEX ix_trips_user_id ON trips (user_id);

CREATE TABLE checklist_items (
	id UUID NOT NULL, 
	trip_id UUID NOT NULL, 
	kind VARCHAR(16) NOT NULL, 
	category VARCHAR(64) NOT NULL, 
	label TEXT NOT NULL, 
	reason TEXT, 
	checked BOOLEAN NOT NULL, 
	source_kind VARCHAR(16) NOT NULL, 
	position INTEGER NOT NULL, 
	PRIMARY KEY (id), 
	CHECK (kind IN ('packing', 'permit', 'document')), 
	CHECK (source_kind IN ('rule', 'curated', 'user')), 
	FOREIGN KEY(trip_id) REFERENCES trips (id) ON DELETE CASCADE
);

CREATE INDEX ix_checklist_items_trip_id ON checklist_items (trip_id);

CREATE TABLE trip_days (
	id SERIAL NOT NULL, 
	trip_id UUID NOT NULL, 
	day_no INTEGER NOT NULL, 
	date DATE NOT NULL, 
	base TEXT, 
	travel_note TEXT, 
	activities JSONB NOT NULL, 
	PRIMARY KEY (id), 
	UNIQUE (trip_id, day_no), 
	FOREIGN KEY(trip_id) REFERENCES trips (id) ON DELETE CASCADE
);

CREATE INDEX ix_trip_days_trip_id ON trip_days (trip_id);

COMMIT;
