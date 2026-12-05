USE hemotn_lite;

INSERT INTO centre (id, code, nom, ville) VALUES
                                              (1, 'CNTS-TUN', 'Centre National de Transfusion Sanguine', 'Tunis'),
                                              (2, 'CRTS-SOU', 'Centre Régional de Transfusion Sanguine de Sousse', 'Sousse'),
                                              (3, 'CRTS-SFX', 'Centre Régional de Transfusion Sanguine de Sfax', 'Sfax');

INSERT INTO poche (numero, groupe_sanguin, volume, date_prelevement, date_peremption, statut, centre_id) VALUES
                                                                                                             ('PS-0001', 'A+',  450, CURDATE() - INTERVAL 5 DAY,  CURDATE() + INTERVAL 37 DAY, 'DISPONIBLE', 1),
                                                                                                             ('PS-0002', 'A+',  400, CURDATE() - INTERVAL 12 DAY, CURDATE() + INTERVAL 30 DAY, 'DISPONIBLE', 1),
                                                                                                             ('PS-0003', 'O+',  450, CURDATE() - INTERVAL 3 DAY,  CURDATE() + INTERVAL 39 DAY, 'DISPONIBLE', 1),
                                                                                                             ('PS-0004', 'O+',  450, CURDATE() - INTERVAL 20 DAY, CURDATE() + INTERVAL 22 DAY, 'DISPONIBLE', 1),
                                                                                                             ('PS-0005', 'O+',  350, CURDATE() - INTERVAL 8 DAY,  CURDATE() + INTERVAL 34 DAY, 'DISPONIBLE', 1),
                                                                                                             ('PS-0006', 'O-',  450, CURDATE() - INTERVAL 10 DAY, CURDATE() + INTERVAL 32 DAY, 'DISPONIBLE', 1),
                                                                                                             ('PS-0007', 'B+',  450, CURDATE() - INTERVAL 15 DAY, CURDATE() + INTERVAL 27 DAY, 'DISPONIBLE', 1),
                                                                                                             ('PS-0008', 'AB+', 300, CURDATE() - INTERVAL 6 DAY,  CURDATE() + INTERVAL 36 DAY, 'DISPONIBLE', 1),
                                                                                                             ('PS-0009', 'O-',  450, CURDATE() - INTERVAL 4 DAY,  CURDATE() + INTERVAL 38 DAY, 'DISPONIBLE', 2),
                                                                                                             ('PS-0010', 'O-',  450, CURDATE() - INTERVAL 9 DAY,  CURDATE() + INTERVAL 33 DAY, 'DISPONIBLE', 2),
                                                                                                             ('PS-0011', 'O-',  400, CURDATE() - INTERVAL 14 DAY, CURDATE() + INTERVAL 28 DAY, 'DISPONIBLE', 2),
                                                                                                             ('PS-0012', 'O-',  450, CURDATE() - INTERVAL 30 DAY, CURDATE() + INTERVAL 12 DAY, 'DISPONIBLE', 2),
                                                                                                             ('PS-0013', 'A+',  450, CURDATE() - INTERVAL 7 DAY,  CURDATE() + INTERVAL 35 DAY, 'DISPONIBLE', 2),
                                                                                                             ('PS-0014', 'B-',  280, CURDATE() - INTERVAL 11 DAY, CURDATE() + INTERVAL 31 DAY, 'DISPONIBLE', 2),
                                                                                                             ('PS-0015', 'A+',  450, CURDATE() - INTERVAL 2 DAY,  CURDATE() + INTERVAL 40 DAY, 'DISPONIBLE', 3),
                                                                                                             ('PS-0016', 'A+',  450, CURDATE() - INTERVAL 40 DAY, CURDATE() + INTERVAL 2 DAY,  'DISPONIBLE', 3),
                                                                                                             ('PS-0017', 'A+',  400, CURDATE() - INTERVAL 50 DAY, CURDATE() - INTERVAL 8 DAY,  'DISPONIBLE', 3),
                                                                                                             ('PS-0018', 'O+',  450, CURDATE() - INTERVAL 6 DAY,  CURDATE() + INTERVAL 36 DAY, 'DISPONIBLE', 3),
                                                                                                             ('PS-0019', 'O+',  450, CURDATE() - INTERVAL 18 DAY, CURDATE() + INTERVAL 24 DAY, 'UTILISEE',   3),
                                                                                                             ('PS-0020', 'B+',  450, CURDATE() - INTERVAL 25 DAY, CURDATE() + INTERVAL 17 DAY, 'DISPONIBLE', 3);

SELECT COUNT(*) AS nb_poches FROM poche;