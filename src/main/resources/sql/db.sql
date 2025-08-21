drop table if exists swap;
drop table if exists visits;
drop table if exists user;

create table if not exists user (
    user_id int not null primary key auto_increment,
    daily_face_swap_left int not null default 20,
    daily_video_swap_left int not null default 8,
    daily_multi_swap_left int not null default 8,
    daily_batch_swap_left int not null default 3,
    daily_gen_img_left int not null default 50,
    create_at datetime not null default current_timestamp,
    update_at datetime not null default current_timestamp on update current_timestamp
);

create table if not exists swap (
                                    swap_id int not null auto_increment primary key ,
                                    user_id int not null ,
                                    swap_path varchar(1024) default null,
                                    type varchar(128) default null,-- imgSwap,batchSwap,videoSwap,multiSwap,aiGenImg
                                    create_at datetime default now() ,
                                    update_at datetime default now() on update now(),
                                    foreign key (user_id) references user (user_id)
);

create table if not exists visits (
    total_visits int not null default 0
);