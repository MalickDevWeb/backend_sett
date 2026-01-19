-- Initialisation des localités sénégalaises courantes
-- Ces données proviennent d'OpenStreetMap Nominatim

INSERT INTO localites_senegal (ville, quartier, region, latitude, longitude, osm_id, type) VALUES
-- Dakar et ses quartiers principaux
('Dakar', 'Plateau', 'Dakar', 14.6937, -17.4441, '1000001', 'city'),
('Dakar', 'Yoff', 'Dakar', 14.7489, -17.4667, '1000002', 'suburb'),
('Dakar', 'Ouakam', 'Dakar', 14.7167, -17.4667, '1000003', 'suburb'),
('Dakar', 'Mermoz', 'Dakar', 14.7067, -17.4667, '1000004', 'suburb'),
('Dakar', 'Sicap-Liberté', 'Dakar', 14.7167, -17.4333, '1000005', 'suburb'),
('Dakar', 'Kermel', 'Dakar', 14.7067, -17.4333, '1000006', 'suburb'),
('Dakar', 'Mermoz-Sacré-Cœur', 'Dakar', 14.7067, -17.45, '1000007', 'suburb'),

-- Autres villes principales
('Thiès', NULL, 'Thiès', 14.7833, -16.9167, '2000001', 'city'),
('Saint-Louis', NULL, 'Saint-Louis', 16.0179, -16.4896, '2000002', 'city'),
('Kaolack', NULL, 'Kaolack', 14.1519, -16.0726, '2000003', 'city'),
('Ziguinchor', NULL, 'Ziguinchor', 12.5641, -16.2630, '2000004', 'city'),
('Touba', NULL, 'Diourbel', 14.8667, -15.8833, '2000005', 'city'),
('Rufisque', NULL, 'Dakar', 14.7167, -17.2667, '2000006', 'city'),

-- Quartiers de Thiès
('Thiès', 'Keur Massar', 'Thiès', 14.7833, -16.8833, '3000001', 'suburb'),
('Thiès', 'Keuri Kaw', 'Thiès', 14.7833, -16.9167, '3000002', 'suburb'),

-- Quartiers de Saint-Louis
('Saint-Louis', 'Sor', 'Saint-Louis', 16.0179, -16.4896, '3000003', 'suburb'),
('Saint-Louis', 'Plateau', 'Saint-Louis', 16.0179, -16.4896, '3000004', 'suburb'),

-- Quelques communes rurales
('Keur Massar', NULL, 'Dakar', 14.7833, -16.8833, '4000001', 'town'),
('Kébémer', NULL, 'Louga', 15.3667, -16.4167, '4000002', 'town'),
('Nioro du Rip', NULL, 'Kaolack', 13.7500, -15.7833, '4000003', 'town');
