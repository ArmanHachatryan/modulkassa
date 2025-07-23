package ru.modulkassa.fileService.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Объект для заполнений строк из csv, xls, xlsx файла для импорта документов ИМ на вкладке Создать чек
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class IShopRowFormDocSuccess {

	private String number;                // Номер
	private String docType;             // Тип чека
	private String paymentType;         // Способ оплаты
	private String customerContact;       // Телефон или почта покупателя
	private String productName;           // Наименование
	private String price;                 // Цена
	private String quantity;              // Количество
	private String measure;                  // Ед. изм.
	private String sum;                // Сумма
	private String paymentObject;       // Предмет расчета
	private String paymentMethod;  // Признак расчета
	private String taxSystem;             // СНО
	private String vat;                   // НДС
	private String reason;        // Тип коррекции
	private String documentDate;         // Дата совершения расчета
	private String documentNum;    // Номер документа основания коррекции
	private String fiscalSign;                   // ФПД
	private String markingCode;           // Код маркировки

	public IShopRowFormDocSuccess(String[] values) {
		this.number = values[0];
		this.docType = values[1];
		this.paymentType = values[2];
		this.customerContact = values[3];
		this.productName = values[4];
		this.price = values[5];
		this.quantity = values[6];
		this.measure = values[7];
		this.sum = values[8];
		this.paymentObject = values[9];
		this.paymentMethod = values[10];
		this.taxSystem = values[11];
		this.vat = values[12];
		this.reason = values[13];
		this.documentDate = values[14];
		this.documentNum = values[15];
		this.fiscalSign = values[16];
		this.markingCode = values[17];
	}
}
