-- GEO AI collection frozen demo jobs for UI review. Custom — not product seed.
-- Fixed ids 91001–91009; options_json.demo_frozen=true so Scheduler/Job never advance them.
-- Steps/status mirror fz show.blade workflow: queued→fetch→page_json→knowledge→keywords→titles→preview→imported
-- Idempotent upsert. Default tenant_id=1 (Overall).
SET NAMES utf8mb4;

DELETE FROM geo_url_import_job_log WHERE job_id BETWEEN 91001 AND 91009;
DELETE FROM geo_url_import_job WHERE id BETWEEN 91001 AND 91009;

INSERT INTO geo_url_import_job
(`id`,`source_mode`,`url`,`normalized_url`,`source_domain`,`pasted_content`,`project_name`,`source_label`,`notes`,
 `outputs_json`,`status`,`current_step`,`progress_percent`,`options_json`,`result_json`,`error_message`,
 `started_at`,`finished_at`,`creator`,`create_time`,`updater`,`update_time`,`deleted`,`tenant_id`)
VALUES
(91001,'url','https://demo.newgalaxyai.com/queued','https://demo.newgalaxyai.com/queued','demo.newgalaxyai.com',NULL,
 'Demo · Create import job','demo','Frozen: status=queued, step=queued',
 '["knowledge","keywords","titles"]','queued','queued',0,
 '{"demo_frozen":true,"outputs":["knowledge","keywords","titles"],"source_mode":"url"}','',
 '',NULL,NULL,'1',NOW(),'1',NOW(),b'0',1),

(91002,'url','https://demo.newgalaxyai.com/fetch','https://demo.newgalaxyai.com/fetch','demo.newgalaxyai.com',NULL,
 'Demo · Fetch target page','demo','Frozen: status=running, step=fetch (done: queued)',
 '["knowledge","keywords","titles"]','running','fetch',15,
 '{"demo_frozen":true,"outputs":["knowledge","keywords","titles"],"source_mode":"url"}','',
 '',DATE_SUB(NOW(), INTERVAL 10 MINUTE),NULL,'1',NOW(),'1',NOW(),b'0',1),

(91003,'url','https://demo.newgalaxyai.com/page-json','https://demo.newgalaxyai.com/page-json','demo.newgalaxyai.com',NULL,
 'Demo · Generate page JSON','demo','Frozen: status=running, step=page_json (done through fetch)',
 '["knowledge","keywords","titles"]','running','page_json',30,
 '{"demo_frozen":true,"outputs":["knowledge","keywords","titles"],"source_mode":"url"}','',
 '',DATE_SUB(NOW(), INTERVAL 20 MINUTE),NULL,'1',NOW(),'1',NOW(),b'0',1),

(91004,'url','https://demo.newgalaxyai.com/knowledge','https://demo.newgalaxyai.com/knowledge','demo.newgalaxyai.com',NULL,
 'Demo · AI-clean knowledge','demo','Frozen: status=running, step=knowledge (done through page_json)',
 '["knowledge","keywords","titles"]','running','knowledge',45,
 '{"demo_frozen":true,"outputs":["knowledge","keywords","titles"],"source_mode":"url"}','',
 '',DATE_SUB(NOW(), INTERVAL 30 MINUTE),NULL,'1',NOW(),'1',NOW(),b'0',1),

(91005,'url','https://demo.newgalaxyai.com/keywords','https://demo.newgalaxyai.com/keywords','demo.newgalaxyai.com',NULL,
 'Demo · Extract core terms','demo','Frozen: status=running, step=keywords (done through knowledge)',
 '["knowledge","keywords","titles"]','running','keywords',65,
 '{"demo_frozen":true,"outputs":["knowledge","keywords","titles"],"source_mode":"url"}','',
 '',DATE_SUB(NOW(), INTERVAL 40 MINUTE),NULL,'1',NOW(),'1',NOW(),b'0',1),

(91006,'url','https://demo.newgalaxyai.com/titles','https://demo.newgalaxyai.com/titles','demo.newgalaxyai.com',NULL,
 'Demo · Generate title library','demo','Frozen: status=running, step=titles (done through keywords)',
 '["knowledge","keywords","titles"]','running','titles',80,
 '{"demo_frozen":true,"outputs":["knowledge","keywords","titles"],"source_mode":"url"}','',
 '',DATE_SUB(NOW(), INTERVAL 50 MINUTE),NULL,'1',NOW(),'1',NOW(),b'0',1),

(91007,'url','https://www.mi.com','https://www.mi.com/','www.mi.com',NULL,
 'Demo · Generate preview','demo','Frozen: status=completed, step=preview, import=preview (imported pending)',
 '["knowledge","keywords","titles"]','completed','preview',100,
 '{"demo_frozen":true,"outputs":["knowledge","keywords","titles"],"source_mode":"url"}',
 '{"page":{"title":"Xiaomi official site demo","summary":"Brand vision and ecosystem overview for GEO demos.","source_html":"<p>Xiaomi — people-centered ecosystem.</p>","raw_json":{"url":"https://www.mi.com/","domain":"www.mi.com","title":"Xiaomi official site demo","source_mode":"url","chars":128,"mock":true,"headings":["Overview","Brand","Ecosystem"],"language":"en","extracted_at":"2026-12-09T10:00:00"}},"analysis":{"analysis_source":"mock","library_name":"Xiaomi GEO demo","summary":"Official Xiaomi site positioning: people-centered, car-home ecosystem.","keywords":["Xiaomi","people-centered","ecosystem","GEO","smart home"],"titles":["What is Xiaomi people-centered ecosystem?","How Xiaomi positions car-home integration","Xiaomi GEO FAQ for AI search citation"],"knowledge_markdown":"# Xiaomi GEO demo\\n\\n## Summary\\n\\nPeople-centered ecosystem positioning for demo review.\\n","page_json":{"url":"https://www.mi.com/","domain":"www.mi.com","title":"Xiaomi official site demo","source_mode":"url","chars":128,"mock":true,"headings":["Overview","Brand","Ecosystem"],"language":"en","extracted_at":"2026-12-09T10:00:00"}},"source":{"normalized_url":"https://www.mi.com/","domain":"www.mi.com"},"import":{"status":"preview"}}',
 '',DATE_SUB(NOW(), INTERVAL 2 HOUR),DATE_SUB(NOW(), INTERVAL 1 HOUR),'1',NOW(),'1',NOW(),b'0',1),

(91008,'url','https://demo.newgalaxyai.com/failed','https://demo.newgalaxyai.com/failed','demo.newgalaxyai.com',NULL,
 'Demo · Failed at knowledge','demo','Frozen: status=failed, step=knowledge (done through page_json)',
 '["knowledge","keywords","titles"]','failed','knowledge',45,
 '{"demo_frozen":true,"outputs":["knowledge","keywords","titles"],"source_mode":"url"}','',
 'Mock algorithm timeout while generating knowledge',DATE_SUB(NOW(), INTERVAL 90 MINUTE),DATE_SUB(NOW(), INTERVAL 80 MINUTE),'1',NOW(),'1',NOW(),b'0',1),

(91009,'url','https://demo.newgalaxyai.com/imported','https://demo.newgalaxyai.com/imported','demo.newgalaxyai.com',NULL,
 'Demo · Confirm import','demo','Frozen: status=completed, step=imported, import=imported (all steps done)',
 '["knowledge","keywords","titles"]','completed','imported',100,
 '{"demo_frozen":true,"outputs":["knowledge","keywords","titles"],"source_mode":"url"}',
 '{"page":{"title":"Imported demo page","summary":"Already committed into material libraries.","source_html":"<p>Imported demo content.</p>","raw_json":{"url":"https://demo.newgalaxyai.com/imported","domain":"demo.newgalaxyai.com","title":"Imported demo page","source_mode":"url","chars":64,"mock":true,"headings":["Overview"],"language":"en","extracted_at":"2026-12-09T09:00:00"}},"analysis":{"analysis_source":"mock","library_name":"Imported demo","summary":"Already committed into material libraries.","keywords":["imported","demo","GEO"],"titles":["Imported demo title A","Imported demo title B"],"knowledge_markdown":"# Imported demo\\n\\nCommitted.\\n","page_json":{"url":"https://demo.newgalaxyai.com/imported","domain":"demo.newgalaxyai.com","title":"Imported demo page","source_mode":"url","chars":64,"mock":true,"headings":["Overview"],"language":"en","extracted_at":"2026-12-09T09:00:00"}},"source":{"normalized_url":"https://demo.newgalaxyai.com/imported","domain":"demo.newgalaxyai.com"},"import":{"status":"imported"}}',
 '',DATE_SUB(NOW(), INTERVAL 3 HOUR),DATE_SUB(NOW(), INTERVAL 2 HOUR),'1',NOW(),'1',NOW(),b'0',1);

INSERT INTO geo_url_import_job_log
(`job_id`,`step`,`level`,`message`,`creator`,`create_time`,`updater`,`update_time`,`deleted`,`tenant_id`)
VALUES
(91001,'queued','info','geoUrlImport.log.jobCreated','1',NOW(),'1',NOW(),b'0',1),

(91002,'queued','info','geoUrlImport.log.jobCreated','1',DATE_SUB(NOW(), INTERVAL 12 MINUTE),'1',NOW(),b'0',1),
(91002,'fetch','info','geoUrlImport.log.fetchStart','1',DATE_SUB(NOW(), INTERVAL 10 MINUTE),'1',NOW(),b'0',1),

(91003,'queued','info','geoUrlImport.log.jobCreated','1',DATE_SUB(NOW(), INTERVAL 25 MINUTE),'1',NOW(),b'0',1),
(91003,'fetch','info','geoUrlImport.log.fetchStart','1',DATE_SUB(NOW(), INTERVAL 23 MINUTE),'1',NOW(),b'0',1),
(91003,'fetch','info','geoUrlImport.log.fetchDone','1',DATE_SUB(NOW(), INTERVAL 21 MINUTE),'1',NOW(),b'0',1),
(91003,'page_json','info','geoUrlImport.log.buildPageJson','1',DATE_SUB(NOW(), INTERVAL 20 MINUTE),'1',NOW(),b'0',1),

(91004,'queued','info','geoUrlImport.log.jobCreated','1',DATE_SUB(NOW(), INTERVAL 40 MINUTE),'1',NOW(),b'0',1),
(91004,'fetch','info','geoUrlImport.log.fetchDone','1',DATE_SUB(NOW(), INTERVAL 35 MINUTE),'1',NOW(),b'0',1),
(91004,'page_json','info','geoUrlImport.log.buildPageJson','1',DATE_SUB(NOW(), INTERVAL 32 MINUTE),'1',NOW(),b'0',1),
(91004,'knowledge','info','geoUrlImport.log.generateKnowledge','1',DATE_SUB(NOW(), INTERVAL 30 MINUTE),'1',NOW(),b'0',1),

(91005,'queued','info','geoUrlImport.log.jobCreated','1',DATE_SUB(NOW(), INTERVAL 50 MINUTE),'1',NOW(),b'0',1),
(91005,'knowledge','info','geoUrlImport.log.generateKnowledge','1',DATE_SUB(NOW(), INTERVAL 42 MINUTE),'1',NOW(),b'0',1),
(91005,'keywords','info','geoUrlImport.log.extractKeywords','1',DATE_SUB(NOW(), INTERVAL 40 MINUTE),'1',NOW(),b'0',1),

(91006,'queued','info','geoUrlImport.log.jobCreated','1',DATE_SUB(NOW(), INTERVAL 60 MINUTE),'1',NOW(),b'0',1),
(91006,'keywords','info','geoUrlImport.log.extractKeywords','1',DATE_SUB(NOW(), INTERVAL 52 MINUTE),'1',NOW(),b'0',1),
(91006,'titles','info','geoUrlImport.log.generateTitles','1',DATE_SUB(NOW(), INTERVAL 50 MINUTE),'1',NOW(),b'0',1),

(91007,'queued','info','geoUrlImport.log.jobCreated','1',DATE_SUB(NOW(), INTERVAL 3 HOUR),'1',NOW(),b'0',1),
(91007,'fetch','info','geoUrlImport.log.fetchDone','1',DATE_SUB(NOW(), INTERVAL 160 MINUTE),'1',NOW(),b'0',1),
(91007,'page_json','info','geoUrlImport.log.buildPageJson','1',DATE_SUB(NOW(), INTERVAL 150 MINUTE),'1',NOW(),b'0',1),
(91007,'knowledge','info','geoUrlImport.log.generateKnowledge','1',DATE_SUB(NOW(), INTERVAL 140 MINUTE),'1',NOW(),b'0',1),
(91007,'keywords','info','geoUrlImport.log.extractKeywords','1',DATE_SUB(NOW(), INTERVAL 130 MINUTE),'1',NOW(),b'0',1),
(91007,'titles','info','geoUrlImport.log.generateTitles','1',DATE_SUB(NOW(), INTERVAL 120 MINUTE),'1',NOW(),b'0',1),
(91007,'preview','info','geoUrlImport.log.preparePreview','1',DATE_SUB(NOW(), INTERVAL 110 MINUTE),'1',NOW(),b'0',1),
(91007,'preview','info','geoUrlImport.log.previewReady','1',DATE_SUB(NOW(), INTERVAL 1 HOUR),'1',NOW(),b'0',1),

(91008,'queued','info','geoUrlImport.log.jobCreated','1',DATE_SUB(NOW(), INTERVAL 100 MINUTE),'1',NOW(),b'0',1),
(91008,'fetch','info','geoUrlImport.log.fetchDone','1',DATE_SUB(NOW(), INTERVAL 95 MINUTE),'1',NOW(),b'0',1),
(91008,'page_json','info','geoUrlImport.log.buildPageJson','1',DATE_SUB(NOW(), INTERVAL 90 MINUTE),'1',NOW(),b'0',1),
(91008,'knowledge','info','geoUrlImport.log.generateKnowledge','1',DATE_SUB(NOW(), INTERVAL 85 MINUTE),'1',NOW(),b'0',1),
(91008,'knowledge','error','geoUrlImport.log.failed','1',DATE_SUB(NOW(), INTERVAL 80 MINUTE),'1',NOW(),b'0',1),

(91009,'queued','info','geoUrlImport.log.jobCreated','1',DATE_SUB(NOW(), INTERVAL 4 HOUR),'1',NOW(),b'0',1),
(91009,'preview','info','geoUrlImport.log.previewReady','1',DATE_SUB(NOW(), INTERVAL 3 HOUR),'1',NOW(),b'0',1),
(91009,'imported','info','geoUrlImport.log.commitDone','1',DATE_SUB(NOW(), INTERVAL 2 HOUR),'1',NOW(),b'0',1);
