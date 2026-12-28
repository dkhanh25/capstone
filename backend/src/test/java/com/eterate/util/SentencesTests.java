package com.eterate.util;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SentencesTests {

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "Gửi 0 thì từ chối. Nếu viết nhầm n < 0 thì sai. | Gửi 0 thì từ chối./Nếu viết nhầm n < 0 thì sai.",
            "tu 6 tuoi tro len phai mua ve. minh thu 5 tuoi | tu 6 tuoi tro len phai mua ve./minh thu 5 tuoi",
            "2 ký tự: từ chối. 3 ký tự: nhận. | 2 ký tự: từ chối./3 ký tự: nhận.",
            "Vì sao lỗi xảy ra? Biến i chạy quá… Đã sửa! | Vì sao lỗi xảy ra?/Biến i chạy quá…/Đã sửa!",
            "“Tôi thấy sai.” Tôi sửa lại. | “Tôi thấy sai.”/Tôi sửa lại.",
            "Tổng 3.5 kg, xem a.b.c và main.py | Tổng 3.5 kg, xem a.b.c và main.py",
            "return n > 5 ? true : false; | return n > 5 ? true : false;",
            "if (post.authorId !== session.userId) return; | if (post.authorId !== session.userId) return;",
            "Thử 0, 1, v.v. Sau đó chạy lại. | Thử 0, 1, v.v. Sau đó chạy lại.",
            "Ở TP. Hồ Chí Minh có mưa. | Ở TP. Hồ Chí Minh có mưa.",
            "1. Mở trang Đơn hàng. 2. Bấm Lưu. | 1. Mở trang Đơn hàng./2. Bấm Lưu." })
    void endsASentenceOnlyAtItsRealEnd(String line, String sentences) {
        assertThat(Sentences.split(line)).extracting(String::strip)
                .containsExactlyElementsOf(Arrays.asList(sentences.split("/")));
        assertThat(String.join("", Sentences.split(line))).isEqualTo(line);
    }
}
