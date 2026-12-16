ALTER TABLE pets
ADD CONSTRAINT unique_pet_name_per_owner UNIQUE (owner_id, name);