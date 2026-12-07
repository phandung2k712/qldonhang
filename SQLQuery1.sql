
CREATE DATABASE QuanLyThueTrangPhuc;
GO

USE QuanLyThueTrangPhuc;
GO

CREATE TABLE don_hang (
    id INT IDENTITY(1,1) PRIMARY KEY,
    ten_khach_hang NVARCHAR(100) NOT NULL,
    sdt VARCHAR(15),
    dia_chi NVARCHAR(255),

    ten_don_hang NVARCHAR(150) NOT NULL,
    ma_hang VARCHAR(50) NOT NULL,

    tong_don_gia DECIMAL(18,2) DEFAULT 0,
    giam_gia DECIMAL(18,2) DEFAULT 0,
    thue_phan_tram INT DEFAULT 0,
    thanh_tien DECIMAL(18,2) DEFAULT 0,
    tam_thu DECIMAL(18,2) DEFAULT 0,
    tien_khach_dua DECIMAL(18,2) DEFAULT 0,
    tien_thoi_lai DECIMAL(18,2) DEFAULT 0,

    ngay_tao DATETIME DEFAULT GETDATE()
);
GO

CREATE TABLE chi_tiet_hang_hoa (
    id INT IDENTITY(1,1) PRIMARY KEY,
    don_hang_id INT NOT NULL,

    ma_hang VARCHAR(50) NOT NULL,
    ten_don_hang NVARCHAR(150),

    so_luong INT NOT NULL,
    don_gia DECIMAL(18,2) NOT NULL,

    ten_khach_hang NVARCHAR(100),
    sdt VARCHAR(15),

    ngay_thue NVARCHAR(100),
    ngay_tra NVARCHAR(100),

    CONSTRAINT FK_chi_tiet_don_hang
    FOREIGN KEY (don_hang_id)
    REFERENCES don_hang(id)
    ON DELETE CASCADE
);
GO
USE QuanLyThueTrangPhuc;
GO

SELECT * FROM don_hang;
SELECT * FROM chi_tiet_hang_hoa;