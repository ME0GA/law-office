

CREATE TABLE users (
    user_code   NUMBER PRIMARY KEY,
    username    VARCHAR2(50)  NOT NULL UNIQUE,
    password    VARCHAR2(50)  NOT NULL,
    full_name   VARCHAR2(100) NOT NULL,
    user_type   VARCHAR2(50)  NOT NULL CHECK (user_type IN
                ('محامي صاحب المكتب','محامي مشارك','مساعد قانوني','محاسب','سكرتارية')),
    permissions VARCHAR2(200),
    status      VARCHAR2(20)  DEFAULT 'فعال' CHECK (status IN ('فعال','غير فعال'))
);

CREATE TABLE clients (
    client_code NUMBER PRIMARY KEY,
    client_name VARCHAR2(100) NOT NULL,
    national_id VARCHAR2(30),
    poa_number  VARCHAR2(50),
    poa_date    DATE,
    poa_office  VARCHAR2(100),
    phone       VARCHAR2(20),
    email       VARCHAR2(100),
    address     VARCHAR2(200),
    client_role VARCHAR2(30) CHECK (client_role IN ('مدعي','مدعى عليه','مجني عليه','متهم')),
    notes       VARCHAR2(300)
);

CREATE TABLE opponents (
    opponent_code    NUMBER PRIMARY KEY,
    opponent_name    VARCHAR2(100) NOT NULL,
    national_id      VARCHAR2(30),
    lawyer_name      VARCHAR2(100),
    lawyer_phone     VARCHAR2(20),
    opponent_role    VARCHAR2(100),
    announce_address VARCHAR2(200)
);

CREATE TABLE cases (
    case_code          NUMBER PRIMARY KEY,
    client_code        NUMBER NOT NULL,
    opponent_code      NUMBER,
    court_case_number  VARCHAR2(50),
    roll_number        VARCHAR2(50),
    case_year          NUMBER,
    court_name         VARCHAR2(100),
    circuit            VARCHAR2(100),
    case_type          VARCHAR2(30) CHECK (case_type IN
                       ('مدني','جنائي','تجاري','أحوال شخصية','إداري')),
    subject            VARCHAR2(400),
    responsible_lawyer VARCHAR2(100),
    case_status        VARCHAR2(30) DEFAULT 'متداولة' CHECK (case_status IN
                       ('متداولة','محجوزة للحكم','منتهية','كسبت','خسرت')),
    CONSTRAINT fk_cases_client   FOREIGN KEY (client_code)   REFERENCES clients (client_code),
    CONSTRAINT fk_cases_opponent FOREIGN KEY (opponent_code) REFERENCES opponents (opponent_code)
);

CREATE TABLE sessions (
    session_code      NUMBER PRIMARY KEY,
    case_code         NUMBER NOT NULL,
    session_date      DATE NOT NULL,
    session_time      VARCHAR2(20),
    previous_decision VARCHAR2(400),
    required_prep     VARCHAR2(50) CHECK (required_prep IN
                      ('مذكرة دفاع','مستندات','حضور شهود','إعلان')),
    assigned_lawyer   VARCHAR2(100),
    session_status    VARCHAR2(30) DEFAULT 'قادمة' CHECK (session_status IN
                      ('قادمة','تم الحضور','تم التأجيل')),
    CONSTRAINT fk_sessions_case FOREIGN KEY (case_code) REFERENCES cases (case_code)
);

CREATE TABLE documents (
    document_code NUMBER PRIMARY KEY,
    case_code     NUMBER NOT NULL,
    document_name VARCHAR2(150) NOT NULL,
    document_type VARCHAR2(50),
    file_path     VARCHAR2(400),
    added_date    DATE DEFAULT SYSDATE,
    description   VARCHAR2(400),
    CONSTRAINT fk_documents_case FOREIGN KEY (case_code) REFERENCES cases (case_code)
);

CREATE TABLE fees_expenses (
    invoice_code     NUMBER PRIMARY KEY,
    case_code        NUMBER NOT NULL,
    client_code      NUMBER NOT NULL,
    total_fees       NUMBER(12,2) DEFAULT 0,
    actual_expenses  NUMBER(12,2) DEFAULT 0,
    paid_amount      NUMBER(12,2) DEFAULT 0,
    remaining_amount NUMBER(12,2) GENERATED ALWAYS AS
                     (total_fees + actual_expenses - paid_amount) VIRTUAL,
    payment_method   VARCHAR2(30) DEFAULT 'نقدي' CHECK (payment_method IN
                     ('نقدي','شيك','تحويل بنكي')),
    payment_date     DATE,
    CONSTRAINT fk_fees_case   FOREIGN KEY (case_code)   REFERENCES cases (case_code),
    CONSTRAINT fk_fees_client FOREIGN KEY (client_code) REFERENCES clients (client_code)
);

CREATE SEQUENCE seq_users START WITH 1;
CREATE OR REPLACE TRIGGER trg_users BEFORE INSERT ON users FOR EACH ROW BEGIN IF :NEW.user_code IS NULL THEN :NEW.user_code := seq_users.NEXTVAL; END IF; END;
/
CREATE SEQUENCE seq_clients START WITH 1;
CREATE OR REPLACE TRIGGER trg_clients BEFORE INSERT ON clients FOR EACH ROW BEGIN IF :NEW.client_code IS NULL THEN :NEW.client_code := seq_clients.NEXTVAL; END IF; END;
/
CREATE SEQUENCE seq_opponents START WITH 1;
CREATE OR REPLACE TRIGGER trg_opponents BEFORE INSERT ON opponents FOR EACH ROW BEGIN IF :NEW.opponent_code IS NULL THEN :NEW.opponent_code := seq_opponents.NEXTVAL; END IF; END;
/
CREATE SEQUENCE seq_cases START WITH 1;
CREATE OR REPLACE TRIGGER trg_cases BEFORE INSERT ON cases FOR EACH ROW BEGIN IF :NEW.case_code IS NULL THEN :NEW.case_code := seq_cases.NEXTVAL; END IF; END;
/
CREATE SEQUENCE seq_sessions START WITH 1;
CREATE OR REPLACE TRIGGER trg_sessions BEFORE INSERT ON sessions FOR EACH ROW BEGIN IF :NEW.session_code IS NULL THEN :NEW.session_code := seq_sessions.NEXTVAL; END IF; END;
/
CREATE SEQUENCE seq_documents START WITH 1;
CREATE OR REPLACE TRIGGER trg_documents BEFORE INSERT ON documents FOR EACH ROW BEGIN IF :NEW.document_code IS NULL THEN :NEW.document_code := seq_documents.NEXTVAL; END IF; END;
/
CREATE SEQUENCE seq_fees_expenses START WITH 1;
CREATE OR REPLACE TRIGGER trg_fees_expenses BEFORE INSERT ON fees_expenses FOR EACH ROW BEGIN IF :NEW.invoice_code IS NULL THEN :NEW.invoice_code := seq_fees_expenses.NEXTVAL; END IF; END;
/

INSERT INTO users (username, password, full_name, user_type, permissions, status)
VALUES ('admin', 'admin', 'مدير النظام', 'محامي صاحب المكتب', 'كل الصلاحيات', 'فعال');
INSERT INTO users (username, password, full_name, user_type, permissions, status)
VALUES ('accountant', '1234', 'أحمد المحاسب', 'محاسب', 'الأتعاب والتقارير', 'فعال');
INSERT INTO users (username, password, full_name, user_type, permissions, status)
VALUES ('secretary', '1234', 'منى السكرتيرة', 'سكرتارية', 'الموكلين والجلسات', 'فعال');


COMMIT;

CREATE TABLE activity_log (
    log_code NUMBER PRIMARY KEY,
    username VARCHAR2(50),
    action VARCHAR2(50),
    details VARCHAR2(200),
    log_time TIMESTAMP DEFAULT SYSTIMESTAMP
);
CREATE SEQUENCE seq_activity_log START WITH 1;
CREATE OR REPLACE TRIGGER trg_activity_log BEFORE INSERT ON activity_log FOR EACH ROW BEGIN IF :NEW.log_code IS NULL THEN :NEW.log_code := seq_activity_log.NEXTVAL; END IF; END;
/
