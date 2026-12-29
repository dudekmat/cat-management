INSERT INTO food (name, type_id, price, rating, image_url, net_mass_grams, created_at)
SELECT s.name, t.id, s.price, s.rating, s.image_url, s.net_mass_grams, now()
FROM (VALUES
  ('Feringa', 'Dry', 28.00, 5, 'https://shop-cdn-m.mediazs.com/bilder/mieszany/pakiet/prbny/feringa/adult/karma/sucha/2/400/64588_pla_feringa_trofu_truthahn_400g_2.jpg', 750),
  ('Macs', 'Wet', 25.20, 4, 'https://shop-cdn-m.mediazs.com/bilder/macs/cat/karma/dla/kota/x/g/8/400/69644_pla_macs_ente_pute_huhn_800g_8.jpg', 400),
  ('Catz Finefood', 'Wet', 28.75, 5, 'https://shop-cdn-m.mediazs.com/bilder/pakiet/prbny/catz/finefood/x/g/6/400/349318_catzfine_geflueggarn_6.jpg', 400),
  ('Applaws', 'Dry', 23.25, 3, 'https://shop-cdn-m.mediazs.com/bilder/applaws/adult/z/kurczakiem/9/400/135371_applawsadulthuhn_9.jpg', 1000),
  ('Smilla Adult Sensitive', 'Dry', 24.75, 2, 'https://shop-cdn-m.mediazs.com/bilder/smilla/adult/sensitive/bez/zb/2/400/110020_pla_smilla_sensitiveadult_poultry_1kg_2.jpg', 1000),
  ('Royal Canin Sterilised 7+', 'Dry', 32.50, 2, 'https://shop-cdn-m.mediazs.com/bilder/royal/canin/sterilised/0/400/rc_fhn_sterilised7_mv_eretailkit_pl_pl_0.jpg', 1000),
  ('Animonda Carny Adult', 'Wet', 18.00, 2, 'https://shop-cdn-m.mediazs.com/bilder/animonda/carny/adult/x/g/6/400/51013_pla_animonda_carny_adult_multifleisch_cocktail_400g_hs_01_6.jpg', 400),
  ('Miamor Feine Filets', 'Wet', 19.00, 2, 'https://shop-cdn-m.mediazs.com/bilder/miamor/feine/filets/w/puszkach/x/g/9/400/62025_pla_finnern_miamor_feinefilets_jelly_thunreis_185g_hs_01_9.jpg', 185),
  ('Cosma Original', 'Wet', 24.75, 4, 'https://shop-cdn-m.mediazs.com/bilder/cosma/original/w/galarecie/x/g/0/400/1_36637_pla_cosma_original_chicken_400g_0.jpg', 400),
  ('Josera Nature Cat', 'Dry', 28.15, 3, 'https://shop-cdn-m.mediazs.com/bilder/josera/nature/cat/3/400/97618_pla_foodforplanet_josera_naturecat_10kg_3.jpg', 1000)
) AS s (name, type_name, price, rating, image_url, net_mass_grams)
JOIN food_type t ON t.name = s.type_name
WHERE NOT EXISTS (SELECT 1 FROM food);
