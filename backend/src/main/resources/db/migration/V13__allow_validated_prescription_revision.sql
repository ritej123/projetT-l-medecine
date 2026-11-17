ALTER TABLE prescription_revisions
    DROP CONSTRAINT prescription_revisions_change_type_check;

ALTER TABLE prescription_revisions
    ADD CONSTRAINT prescription_revisions_change_type_check
        CHECK (change_type IN ('CREATED', 'GENERATED', 'EDITED', 'SIGNED', 'VALIDATED'));
