package com.chinashb.www.mobileerp.funs;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.text.TextUtils;
import android.util.Base64;
import android.util.Log;

import com.chinashb.www.mobileerp.basicobject.BoxItemEntity;
import com.chinashb.www.mobileerp.basicobject.IstPlaceEntity;
import com.chinashb.www.mobileerp.basicobject.JUser;
import com.chinashb.www.mobileerp.basicobject.MpiWcBean;
import com.chinashb.www.mobileerp.basicobject.PlanInnerDetailEntity;
import com.chinashb.www.mobileerp.basicobject.PlannInnerDetailContainBackupEntity;
import com.chinashb.www.mobileerp.basicobject.UserInfoEntity;
import com.chinashb.www.mobileerp.basicobject.WsResult;
import com.chinashb.www.mobileerp.bean.BUItemBean;
import com.chinashb.www.mobileerp.bean.DepartmentBean;
import com.chinashb.www.mobileerp.bean.MWIssueItemOutParam;
import com.chinashb.www.mobileerp.bean.PanDianItemBean;
import com.chinashb.www.mobileerp.bean.ProductFeeRdmBean;
import com.chinashb.www.mobileerp.bean.ResearchItemBean;
import com.chinashb.www.mobileerp.bean.SendGoodsSearchItemBean;
import com.chinashb.www.mobileerp.bean.ShipWorkActiveBean;
import com.chinashb.www.mobileerp.bean.ShipWorkLineBean;
import com.chinashb.www.mobileerp.bean.ShipWorkOrderBean;
import com.chinashb.www.mobileerp.bean.ShipWorkPalletBean;
import com.chinashb.www.mobileerp.bean.ShipWorkStageAreaBean;
import com.chinashb.www.mobileerp.bean.StockInPurchaseOrderBean;
import com.chinashb.www.mobileerp.bean.StockPermittedBean;
import com.chinashb.www.mobileerp.bean.WarehouseMenuPermissionBean;
import com.chinashb.www.mobileerp.bean.entity.WCSubProductItemEntity;
import com.chinashb.www.mobileerp.singleton.UserSingleton;
import com.chinashb.www.mobileerp.utils.JsonUtil;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.chinashb.www.mobileerp.upgrade.UpgradeStateStore;
import com.google.gson.reflect.TypeToken;

import org.ksoap2.SoapEnvelope;
import org.ksoap2.SoapFault;
import org.ksoap2.serialization.MarshalDate;
import org.ksoap2.serialization.PropertyInfo;
import org.ksoap2.serialization.SoapObject;
import org.ksoap2.serialization.SoapPrimitive;
import org.ksoap2.serialization.SoapSerializationEnvelope;
import org.ksoap2.transport.HttpTransportSE;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static com.chinashb.www.mobileerp.funs.CommonUtil.isNothing2String;

//这里的T只是为了getcommonbean方法使用
public class WebServiceUtil {

    public static final String IP = "http://WMS.SHBGROUP.COM";
    public static String Current_Net_Link = "Intranet";
    private static String NAMESPACE = "http://tempuri.org/";

    //john 2023-02-08 调整过之后还是要加的,
//    这个是正式发布版本
    private static String URL = IP + ":8188/Test_Wss/Service.svc";
    private static String URL_Internet = IP + ":8188/Test_Wss/Service.svc";

    //正式环境的另一个测试方式,小范围测试
//    private static String URL = IP + ":8188/Test_WSS_ForCheck/Service.svc";
//    private static String URL_Internet = IP + ":8188/Test_WSS_ForCheck/Service.svc";

    //john 2024-01-04 添加手机测试环境
    private static String URL_Test = IP + ":8188/Test_Wss_Test_Environment/Service.svc";
    private static String URL_Internet_Test = IP + ":8188/Test_Wss_Test_Environment/Service.svc";

    private static String URL_QueryWage = IP + ":8188/WageQueryWeb/Service.svc";
    private static String URL_Internet_QueryWage = IP + ":8188/WageQueryWeb/Service.svc";



    private static String URL_Intranet = "http://172.16.1.26:8100/Test_Wss/Service.svc";
    private static String URL_Intranet_Test = "http://172.16.1.26:8100/Test_Wss_Test_Environment/Service.svc";





    private static String SOAP_ACTION = "http://tempuri.org/IService/";
    private static String SOAP_ACTION2 = "http://tempuri.org/IService2/";

    private static String key = "Money_For_GodMoneyForGod";


    //private int

    public static void set_net_link_to_intranet() {
//        URL = URL_Intranet;
//        URL = UserSingleton.get().isServerBack() ?  URL_Intranet_BackUp :URL_Intranet;
        URL = UserSingleton.get().isTestEnvironment() ? URL_Intranet_Test : URL_Intranet;
        Current_Net_Link = "Intranet";
    }

    public static void set_net_link_to_internet() {
//        URL = URL_Internet;
//        URL = UserSingleton.get().isServerBack() ? URL_Internet_BackUp : URL_Internet;
        URL = UserSingleton.get().isTestEnvironment() ? URL_Internet_Test : URL_Internet;
        Current_Net_Link = "Internet";
    }

    //                op_Commit_Work_line_Item_Non_Plan(Bu_ID , Exer ,
//                        Item_ID , IV_ID ,
//                        LotID , LotNo ,
//                        Ist_ID , Sub_Ist_ID ,
//                        SMLI_ID , SMM_ID , SMT_ID ,
//                        Qty As Double, txtEntity , txtRecord , Remark , WC_ID )


    public static WsResult test() {
        String webMethodName = "IService2_op_Test2";
        SoapSerializationEnvelope envelope = invokeSupplierWS(new ArrayList<PropertyInfo>(), webMethodName);
        if (envelope != null) {
            if (envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
                result.setResult(false);
                return result;
            } else {
                SoapObject obj = (SoapObject) envelope.bodyIn;
                WsResult ws_result = Get_WS_Result(obj);
                return ws_result;
            }
        }
        return null;
    }

    /**
     * created by code-x John
     * start: 2026-05-02 15:06:28 CST
     * end: 2026-05-02 15:06:28 CST
     *
     * 结果json示例:
     * [
     *   {"HR_ID":26009,"ModuleCode":"PART","MenuCode":"PART_STOCK_IN","MenuTitle":"扫描入库","Permit":true,"SortNo":10},
     *   {"HR_ID":26009,"ModuleCode":"PART","MenuCode":"PART_FREEZE","MenuTitle":"冻结库存","Permit":false,"SortNo":40}
     * ]
     */
    public static List<WarehouseMenuPermissionBean> getWarehouseMenuPermissionList(String sql) {
        String resultData = getJsonDataBySQL(sql);
        if (resultData == null) {
            return null;
        }
        Type type = new TypeToken<List<WarehouseMenuPermissionBean>>() {
        }.getType();
        return JsonUtil.parseJsonToObject(resultData, type);
    }

    /**
     * created by code-x John
     * start: 2026-05-02 15:06:28 CST
     * end: 2026-05-02 15:06:28 CST
     *
     * 建议后台表字段:
     * HR_ID, ModuleCode, MenuCode, MenuTitle, Permit, SortNo
     */
    public static String buildWarehouseMenuPermissionSql(int hrId, String moduleCode) {
        return " Select HR_ID, ModuleCode, MenuCode, MenuTitle, Permit, SortNo " +
                " From Mobile_Menu_Permission " +
                " Where HR_ID = " + hrId +
                " And ModuleCode = '" + moduleCode + "' " +
                " Order By SortNo, MenuCode ";
    }


    public static WsResult getAnotherTest(String productCode) {
        String webMethodName = "getAnotherTest";

        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        PropertyInfo propertyInfo1 = new PropertyInfo();
        propertyInfo1.setName("productCode");
        propertyInfo1.setValue(productCode);
        propertyInfo1.setType(String.class);
        propertyInfos.add(propertyInfo1);

//        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
//        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);

        SoapSerializationEnvelope envelope = null;
        // Create request
        SoapObject soapObject = new SoapObject(NAMESPACE, webMethodName);
        for (PropertyInfo propertyInfo : propertyInfos) {
            soapObject.addProperty(propertyInfo);
        }

        // Create envelope
        envelope = new SoapSerializationEnvelope(SoapEnvelope.VER11);
        envelope.dotNet = true;
        envelope.bodyOut = soapObject;

        // Set output SOAP object
        envelope.setOutputSoapObject(soapObject);
        new MarshalDate().register(envelope);

        // Create HTTP call object


        HttpTransportSE androidHttpTransport = new HttpTransportSE(URL);
        androidHttpTransport.debug = true;
        try {
            // Invole web service
            androidHttpTransport.call(SOAP_ACTION2 + webMethodName, envelope);
            // Get the response
            envelope.getResponse();
        } catch (Exception e) {
            e.printStackTrace();
//			resTxt = "Error occured";
//            ToastUtil.showToastLong(e.getMessage());
        }
//        return envelope;
        if (envelope != null) {
            if (envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
                result.setResult(false);
                return result;
            } else {
                SoapObject obj = (SoapObject) envelope.bodyIn;
                WsResult ws_result = Get_WS_Result(obj);
                return ws_result;
            }
        }
        return null;
    }

//    Public Function op_Insert_Supplier_Income_Box(HR_ID As Integer, HR_Name As String, Company_ID As Integer, Bu_ID As Integer,
//                                                  Supplier_ID As Integer, Item_ID As Integer, IV_ID As Integer,
//                                                  LotDate As Date, LotNo As String, ManuLot As String,
//                                                  IBS_Package_Des As String,
//                                                  PackageInfo As String,
//                                                  PackageN As Integer,
//                                                  DSII_Qty As Decimal,
//                                                  SMLI As System.Collections.Generic.List(Of Long),
//    SMM As System.Collections.Generic.List(Of Long),
//    SMT As System.Collections.Generic.List(Of Long),
//    Remark As String,
//    WSS_Case As t_DS_Item_Income_Case.enWSS_Case,
//    Optional OriDII As t_DS_Item_Income = Nothing,
//    Optional POI_List As List(Of Long) = Nothing,
//    Optional MW As t_mpi_wc = Nothing,
//    Optional WC As t_P_WC = Nothing,
//    Optional OriLot As t_Lot = Nothing,
//    Optional OldLotDate As Date = #1/1/1900#) As Long Implements IService.op_Insert_Supplier_Income_Box

//    public static long op_Insert_Supplier_Income_Box(int HR_ID ,String HR_Name , int Company_ID , int Bu_ID ,
//                                                  int Supplier_ID , int Item_ID , int IV_ID , Date LotDate , String LotNo ,
//                                                     String ManuLot ,String IBS_Package_Des ,String PackageInfo ,int PackageN ,
//                                                  double DSII_Qty ,List<Long> SMLI ,List<Long> SMM ,List<Long> SMT ,String Remark ,int WSS_Case) {
//        String webMethodName = "op_Insert_Supplier_Income_Box";
//        ArrayList<PropertyInfo> propertyInfoList = new ArrayList<>();
//        AddPropertyInfo(propertyInfoList,"HR_ID",HR_ID);
//        AddPropertyInfo(propertyInfoList,"HR_Name",HR_Name);
//        AddPropertyInfo(propertyInfoList,"Company_ID",Company_ID);
//        AddPropertyInfo(propertyInfoList,"Bu_ID","Bu_ID");
//        AddPropertyInfo(propertyInfoList,"Supplier_ID", Supplier_ID );
//
//        AddPropertyInfo(propertyInfoList,"Item_ID",Item_ID);
//        AddPropertyInfo(propertyInfoList,"IV_ID",IV_ID);
//        AddPropertyInfo(propertyInfoList,"LotDate",LotDate);
//        AddPropertyInfo(propertyInfoList,"LotNo","LotNo");
//        AddPropertyInfo(propertyInfoList,"ManuLot", ManuLot );
//
//        AddPropertyInfo(propertyInfoList,"IBS_Package_Des",IBS_Package_Des);
//        AddPropertyInfo(propertyInfoList,"PackageInfo",PackageInfo);
//        AddPropertyInfo(propertyInfoList,"PackageN",PackageN);
//        AddPropertyInfo(propertyInfoList,"DSII_Qty","DSII_Qty");
//        AddPropertyInfo(propertyInfoList,"SMLI", SMLI );
//        AddPropertyInfo(propertyInfoList,"SMM", SMM );
//        AddPropertyInfo(propertyInfoList,"SMT", SMT );
//        AddPropertyInfo(propertyInfoList,"Remark", Remark );
//        AddPropertyInfo(propertyInfoList,"WSS_Case", WSS_Case );
////        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfoList, webMethodName);
//        SoapSerializationEnvelope envelope = invokeSupplierWS_QueryWage(propertyInfoList, webMethodName);
//        if (envelope != null) {
//            if (envelope.bodyIn instanceof SoapFault) {
//                WsResult result = new WsResult();
//                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
//                result.setResult(false);
//                return result;
//            } else {
//                SoapObject obj = (SoapObject) envelope.bodyIn;
//                WsResult ws_result = Get_WS_Result(obj);
//                return ws_result;
//            }
//        }
//
//        return null;
//        return 1;
//    }


//    Public Function op_Product_Pallet_Move(Bu_ID As Integer, Company_ID As Integer, SenderID As Long, ToIst_ID As Long, ToSub_Ist_ID As Long, PalletID As Long) As Web_Answer Implements IService.op_Product_Pallet_Move


//    op_Product_Manu_Out_Return(RequestID As String, LanguageID As Integer, BoxID As Long, EntityID As Integer, EntityName As String, Remark As String, Recorder As Integer, Optional DirectIn As Boolean = False, Optional month As String = "") As Web_Answer

//        Function op_Common_Submit_EOS_Task(SenderID As Long, SenderName As String,
//        DevelopHR_ID As Integer, MainTainHR_ID As Integer, Title As String, Content As String, ImageBinaryStringList As List(Of String)) As Web_Answer

    //通过扫描成品箱码获取其差异，即Eos库存-盘点数
//    HR_ID As Integer, PS_ID As Integer, Bu_ID As Integer, CI_ID As Integer, Ist_ID As Integer, Sub_Ist_ID As Integer
    public static WsResult GetProductCompareCheckInventoryToInv(int BoxID,int PalletID,int PS_ID,int CI_ID,long Ist_ID,long Sub_Ist_ID){
        String webMethodName = "GetProductCompareCheckInventoryToInv";
        ArrayList<PropertyInfo> propertyInfoList = new ArrayList<>();
        AddPropertyInfo(propertyInfoList, "HR_ID", UserSingleton.get().getHRID());
//        AddPropertyInfo(propertyInfoList, "PS_ID", PS_ID);
        AddPropertyInfo(propertyInfoList, "BoxID", BoxID);
        AddPropertyInfo(propertyInfoList, "Pallet_ID", PalletID);
        AddPropertyInfo(propertyInfoList, "PS_ID", PS_ID);
        AddPropertyInfo(propertyInfoList, "Bu_ID", UserSingleton.get().getUserInfo().getBu_ID());
        AddPropertyInfo(propertyInfoList, "CI_ID", CI_ID);
        AddPropertyInfo(propertyInfoList, "Ist_ID", Ist_ID);
        AddPropertyInfo(propertyInfoList, "Sub_Ist_ID", Sub_Ist_ID);


        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfoList, webMethodName);
        if (envelope != null) {
            if (envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
                result.setResult(false);
                return result;
            } else {
                SoapObject obj = (SoapObject) envelope.bodyIn;
                WsResult ws_result = Get_WS_Result(obj);
                return ws_result;
            }
        }

        return null;

    }

    public static WsResult opCommitEOSSingleTaskFromMobile(String title,String Content,List<String> imageBinaryList){
        String webMethodName = "op_Common_Submit_EOS_Task";
        ArrayList<PropertyInfo> propertyInfoList = new ArrayList<>();

        AddPropertyInfo(propertyInfoList, "SenderID", Long.parseLong(UserSingleton.get().getHRID() + ""));
        AddPropertyInfo(propertyInfoList, "SenderName", UserSingleton.get().getHRName());
        AddPropertyInfo(propertyInfoList, "DevelopHR_ID", 26009);
        AddPropertyInfo(propertyInfoList, "MainTainHR_ID", 26009);
        AddPropertyInfo(propertyInfoList, "Title", title);
        AddPropertyInfo(propertyInfoList, "Content", Content);
        AddPropertyInfo(propertyInfoList, "ImageBinaryStringList", imageBinaryList);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfoList, webMethodName);
        if (envelope != null) {
            if (envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
                result.setResult(false);
                return result;
            } else {
                SoapObject obj = (SoapObject) envelope.bodyIn;
                WsResult ws_result = Get_WS_Result(obj);
                return ws_result;
            }
        }

        return null;
    }

//    '成品返工出库,退给entityid,从物控退给产线或返修或包装，这里处理的是手工补打标签,托盘手工
    public static WsResult opProductManualLabelManuOutReturn(long palletID,int EntityID,String EntityName,String Remark){
        String webMethodName = "op_Product_Manual_Pallet_Label_Manu_Out_Return";
        ArrayList<PropertyInfo> propertyInfoList = new ArrayList<>();

        UUID uuid = UUID.randomUUID();
        String uuidStr = uuid.toString();

        int LanguageID = 0;

        AddPropertyInfo(propertyInfoList, "RequestID", uuidStr);
        AddPropertyInfo(propertyInfoList, "LanguageID", LanguageID);
        AddPropertyInfo(propertyInfoList, "Pallet_ID", palletID);
        AddPropertyInfo(propertyInfoList, "EntityID", EntityID);
        AddPropertyInfo(propertyInfoList, "EntityName", EntityName);
        if (TextUtils.isEmpty(Remark)){
            Remark = "";
        }
        AddPropertyInfo(propertyInfoList, "Remark", Remark);
        AddPropertyInfo(propertyInfoList, "Recorder", UserSingleton.get().getHRID());
        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfoList, webMethodName);
        if (envelope != null) {
            if (envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
                result.setResult(false);
                return result;
            } else {
                SoapObject obj = (SoapObject) envelope.bodyIn;
                WsResult ws_result = Get_WS_Result(obj);
                return ws_result;
            }
        }

        return null;
    }

//    Function op_Product_Manual_Not_Pallet_Label_Manu_Out_Return(RequestID As String, LanguageID As Integer, PS_ID As Integer, LotID As Long, Ist_ID As Integer, Sub_Ist_ID As Integer, EntityID As Integer, EntityName As String, Remark As String, Recorder As Integer) As Web_Answer
//    成品返工出库,退给entityid,从物控退给产线或返修或包装，这里处理的是手工补打标签,非 托盘手工
    public static WsResult opProductManualLabelNotPalletManuOutReturn(int PS_ID,long LotID,int Ist_ID,int Sub_Ist_ID,int EntityID,String EntityName,String Remark){
        String webMethodName = "op_Product_Manual_Not_Pallet_Label_Manu_Out_Return";
        ArrayList<PropertyInfo> propertyInfoList = new ArrayList<>();

        UUID uuid = UUID.randomUUID();
        String uuidStr = uuid.toString();

        int LanguageID = 0;

        AddPropertyInfo(propertyInfoList, "RequestID", uuidStr);
        AddPropertyInfo(propertyInfoList, "LanguageID", LanguageID);
        AddPropertyInfo(propertyInfoList, "PS_ID", PS_ID);
        AddPropertyInfo(propertyInfoList, "LotID", LotID);
        AddPropertyInfo(propertyInfoList, "Ist_ID", Ist_ID);
        AddPropertyInfo(propertyInfoList, "Sub_Ist_ID", Sub_Ist_ID);
        AddPropertyInfo(propertyInfoList, "EntityID", EntityID);
        AddPropertyInfo(propertyInfoList, "EntityName", EntityName);
        if (TextUtils.isEmpty(Remark)){
            Remark = "";
        }
        AddPropertyInfo(propertyInfoList, "Remark", Remark);
        AddPropertyInfo(propertyInfoList, "Recorder", UserSingleton.get().getHRID());
        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfoList, webMethodName);
        if (envelope != null) {
            if (envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
                result.setResult(false);
                return result;
            } else {
                SoapObject obj = (SoapObject) envelope.bodyIn;
                WsResult ws_result = Get_WS_Result(obj);
                return ws_result;
            }
        }

        return null;
    }

//    Function op_Product_To_FA_Warehouse_Whole_Box(HR_ID As Integer, Box_ID As Long, Bu_ID As Integer, Ist_ID As Integer, Sub_Ist_ID As Integer)

    public static WsResult opProductToFAWarehouse(long BoxID,int Ist_ID,int Sub_Ist_ID){
        String webMethodName = "op_Product_To_FA_Warehouse_Whole_Box";
        ArrayList<PropertyInfo> propertyInfoList = new ArrayList<>();

        UUID uuid = UUID.randomUUID();
        String uuidStr = uuid.toString();

        int LanguageID = 0;

//        AddPropertyInfo(propertyInfoList, "RequestID", uuidStr);
//        AddPropertyInfo(propertyInfoList, "LanguageID", LanguageID);
        AddPropertyInfo(propertyInfoList, "HR_ID", UserSingleton.get().getHRID());
        AddPropertyInfo(propertyInfoList, "Box_ID", BoxID);
        AddPropertyInfo(propertyInfoList, "Bu_ID", UserSingleton.get().getUserInfo().getBu_ID());
//        AddPropertyInfo(propertyInfos, "HR_Name", UserSingleton.get().getHRName());

//        AddPropertyInfo(propertyInfoList, "EntityID", EntityID);
//
//        AddPropertyInfo(propertyInfoList, "EntityName", EntityName);
//        if (TextUtils.isEmpty(Remark)){
//            Remark = "";
//        }
//        AddPropertyInfo(propertyInfoList, "Remark", Remark);
//        AddPropertyInfo(propertyInfoList, "Recorder", UserSingleton.get().getHRID());

        AddPropertyInfo(propertyInfoList, "Ist_ID", Ist_ID);
        AddPropertyInfo(propertyInfoList, "Sub_Ist_ID", Sub_Ist_ID);
        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfoList, webMethodName);
        if (envelope != null) {
            if (envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);

                result.setResult(false);
                return result;
            } else {
                SoapObject obj = (SoapObject) envelope.bodyIn;
                WsResult ws_result = Get_WS_Result(obj);
                return ws_result;
            }
        }

        return null;
    }

    public static WsResult opProductManuOutReturn(long BoxID,int EntityID,String EntityName,String Remark){
        String webMethodName = "op_Product_Manu_Out_Return";
        ArrayList<PropertyInfo> propertyInfoList = new ArrayList<>();

        UUID uuid = UUID.randomUUID();
        String uuidStr = uuid.toString();

        int LanguageID = 0;

        AddPropertyInfo(propertyInfoList, "RequestID", uuidStr);
        AddPropertyInfo(propertyInfoList, "LanguageID", LanguageID);
        AddPropertyInfo(propertyInfoList, "BoxID", BoxID);
//        AddPropertyInfo(propertyInfos, "HR_ID", UserSingleton.get().getHRID());
//        AddPropertyInfo(propertyInfos, "HR_Name", UserSingleton.get().getHRName());
        AddPropertyInfo(propertyInfoList, "EntityID", EntityID);
        AddPropertyInfo(propertyInfoList, "EntityName", EntityName);
        if (TextUtils.isEmpty(Remark)){
            Remark = "";
        }
        AddPropertyInfo(propertyInfoList, "Remark", Remark);
        AddPropertyInfo(propertyInfoList, "Recorder", UserSingleton.get().getHRID());
        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfoList, webMethodName);
        if (envelope != null) {
            if (envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
                result.setResult(false);
                return result;
            } else {
                SoapObject obj = (SoapObject) envelope.bodyIn;
                WsResult ws_result = Get_WS_Result(obj);
                return ws_result;
            }
        }

        return null;
    }


    public static WsResult get_Logistics_Info_From_Mobile(String Delivery_Note_NO, String Logistics_NO, String Logistics_Company, String Logistics_Contact_Name,
                                                          String Logistics_Driver_Name, String Logistics_Driver_Tel, int Logistics_Status, Date Logistics_Start_Time,
                                                          String Current_Longtitude, String Current_Latitude, String Company_Contact, String Company_Contact_Tel,
                                                          Date Logistics_Arrive_Time, String Logistics_Receiver_Name, String Logistics_Receiver_Tel, String Logistics_Location_Name) {
        String webMethodName = "get_Logistics_Info_From_Mobile";
        ArrayList<PropertyInfo> propertyInfoList = new ArrayList<>();
        AddPropertyInfo(propertyInfoList, "Delivery_Note_NO", Delivery_Note_NO);
//        AddPropertyInfo(propertyInfos, "HR_ID", UserSingleton.get().getHRID());
//        AddPropertyInfo(propertyInfos, "HR_Name", UserSingleton.get().getHRName());
        AddPropertyInfo(propertyInfoList, "Logistics_NO", Logistics_NO);
        AddPropertyInfo(propertyInfoList, "Logistics_Company", Logistics_Company);
        AddPropertyInfo(propertyInfoList, "Logistics_Contact_Name", Logistics_Contact_Name);
        AddPropertyInfo(propertyInfoList, "Logistics_Driver_Name", Logistics_Driver_Name);
        AddPropertyInfo(propertyInfoList, "Logistics_Driver_Tel", Logistics_Driver_Tel);
        AddPropertyInfo(propertyInfoList, "Logistics_Status", Logistics_Status);
        AddPropertyInfo(propertyInfoList, "Logistics_Start_Time", Logistics_Start_Time);
        AddPropertyInfo(propertyInfoList, "Current_Longtitude", Current_Longtitude);
        AddPropertyInfo(propertyInfoList, "Current_Latitude", Current_Latitude);
        AddPropertyInfo(propertyInfoList, "Company_Contact", Company_Contact);
        AddPropertyInfo(propertyInfoList, "Company_Contact_Tel", Company_Contact_Tel);
        AddPropertyInfo(propertyInfoList, "Logistics_Arrive_Time", Logistics_Arrive_Time);
        AddPropertyInfo(propertyInfoList, "Logistics_Receiver_Name", Logistics_Receiver_Name);
        AddPropertyInfo(propertyInfoList, "Logistics_Receiver_Tel", Logistics_Receiver_Tel);
        AddPropertyInfo(propertyInfoList, "Logistics_Location_Name", Logistics_Location_Name);

        System.out.println("================================Delivery_Note_NO = " + Delivery_Note_NO + "Logistics_NO= " + Logistics_NO);
        System.out.println("================================Logistics_Company = " + Logistics_Company + "Logistics_Contact_Name= " + Logistics_Contact_Name);
        System.out.println("================================Logistics_Driver_Name = " + Logistics_Driver_Name + "Logistics_Status= " + Logistics_Status);
        System.out.println("================================Logistics_Start_Time = " + Logistics_Start_Time + "Current_Longtitude= " + Current_Longtitude);
        System.out.println("================================Current_Latitude = " + Current_Latitude + "Company_Contact= " + Company_Contact);
        System.out.println("================================Company_Contact_Tel = " + Company_Contact_Tel + "Logistics_Arrive_Time= " + Logistics_Arrive_Time);
        System.out.println("================================Logistics_Receiver_Name = " + Logistics_Receiver_Name + "Logistics_Receiver_Tel= " + Logistics_Receiver_Tel);
        System.out.println("================================Logistics_Location_Name = " + Logistics_Location_Name);


        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfoList, webMethodName);
        if (envelope != null) {
            if (envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
                result.setResult(false);
                return result;
            } else {
                SoapObject obj = (SoapObject) envelope.bodyIn;
                WsResult ws_result = Get_WS_Result(obj);
                return ws_result;
            }
        }

        return null;
    }

    // codex by john 2026-09-10 10:52 - 物流来料检索
    public static WsResult getLogisticsInfoByMobile(int Bu_ID, int HR_ID, int DateOptionID, int MaterialType, String Keys, boolean OnlyCurrentCompany, int SourceID) {
        String webMethodName = "Get_Logistics_Info_By_Mobile";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        AddPropertyInfo(propertyInfos, "Bu_ID", Bu_ID);
        AddPropertyInfo(propertyInfos, "HR_ID", HR_ID);
        AddPropertyInfo(propertyInfos, "DateOptionID", DateOptionID);
        AddPropertyInfo(propertyInfos, "MaterialType", MaterialType);
        AddPropertyInfo(propertyInfos, "Keys", Keys);
        AddPropertyInfo(propertyInfos, "OnlyCurrentCompany", OnlyCurrentCompany);
        AddPropertyInfo(propertyInfos, "SourceID", SourceID);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        if (envelope != null) {
            if (envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
                result.setResult(false);
                return result;
            } else {
                SoapObject obj = (SoapObject) envelope.bodyIn;
                WsResult ws_result = Get_WS_Result(obj);
                return ws_result;
            }
        }
        return null;
    }

    /**
     * 来料待入库拣货列表。
     * Bu_ID/HR_ID 使用当前登录信息，Keys 为空时传空字符串。
     */
    public static WsResult op_Get_Logistics_Pending_Warehouse_Picking_Data(
            int Bu_ID, int HR_ID, String Keys) {
        String webMethodName = "op_Get_Logistics_Pending_Warehouse_Picking_Data";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        AddPropertyInfo(propertyInfos, "Bu_ID", Bu_ID);
        AddPropertyInfo(propertyInfos, "HR_ID", HR_ID);
        AddPropertyInfo(propertyInfos, "Keys", Keys == null ? "" : Keys);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        if (envelope == null) {
            return null;
        }
        if (envelope.bodyIn == null) {
            WsResult result = new WsResult();
            result.setResult(false);
            result.setErrorInfo("网络请求失败");
            return result;
        }
        if (envelope.bodyIn instanceof SoapFault) {
            WsResult result = new WsResult();
            result.setResult(false);
            result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
            return result;
        }
        SoapObject obj = (SoapObject) envelope.bodyIn;
        return Get_WS_Result(obj);
    }

    //正常成品标签托盘 移库
    public static WsResult moveProductPalletArea(long ToIst_ID, long ToSub_Ist_ID, long PalletID) {
        String webMethodName = "op_Product_Pallet_Move";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        AddPropertyInfo(propertyInfos, "Bu_ID", UserSingleton.get().getUserInfo().getBu_ID());
        AddPropertyInfo(propertyInfos, "Company_ID", UserSingleton.get().getUserInfo().getCompany_ID());
        AddPropertyInfo(propertyInfos, "SenderID", UserSingleton.get().getHRID());
        AddPropertyInfo(propertyInfos, "ToIst_ID", ToIst_ID);
        AddPropertyInfo(propertyInfos, "ToSub_Ist_ID", ToSub_Ist_ID);
        AddPropertyInfo(propertyInfos, "Box_ID", PalletID);

        System.out.println("========================op_Product_Pallet_Move ToSub_Ist_ID:=" + ToSub_Ist_ID + "  Box_ID=" + PalletID);


        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);

        SoapObject obj = (SoapObject) envelope.bodyIn;

        WsResult result = Get_WS_Result(obj);


        return result;
    }

//    手工补打成品标签托盘 移库
    public static WsResult moveProductManuPalletArea(long ToIst_ID, long ToSub_Ist_ID, long PalletID) {
        String webMethodName = "op_Product_Manual_Pallet_Move";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        AddPropertyInfo(propertyInfos, "Bu_ID", UserSingleton.get().getUserInfo().getBu_ID());
        AddPropertyInfo(propertyInfos, "Company_ID", UserSingleton.get().getUserInfo().getCompany_ID());
        AddPropertyInfo(propertyInfos, "SenderID", UserSingleton.get().getHRID());
        AddPropertyInfo(propertyInfos, "ToIst_ID", ToIst_ID);
        AddPropertyInfo(propertyInfos, "ToSub_Ist_ID", ToSub_Ist_ID);
//        AddPropertyInfo(propertyInfos, "Box_ID", PalletID);
        AddPropertyInfo(propertyInfos, "Pallet_ID", PalletID);

        System.out.println("========================op_Product_Manual_Pallet_Move ToSub_Ist_ID:=" + ToSub_Ist_ID + "  Box_ID=" + PalletID);


        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);

        SoapObject obj = (SoapObject) envelope.bodyIn;

        WsResult result = Get_WS_Result(obj);


        return result;
    }

    //正常成品标签 非托盘 移库
    public static WsResult moveProductNotPalletArea(long ToIst_ID, long ToSub_Ist_ID, long PalletID) {
        String webMethodName = "op_Product_Not_Pallet_Move";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        AddPropertyInfo(propertyInfos, "Bu_ID", UserSingleton.get().getUserInfo().getBu_ID());
        AddPropertyInfo(propertyInfos, "Company_ID", UserSingleton.get().getUserInfo().getCompany_ID());
        AddPropertyInfo(propertyInfos, "SenderID", UserSingleton.get().getHRID());
        AddPropertyInfo(propertyInfos, "ToIst_ID", ToIst_ID);
        AddPropertyInfo(propertyInfos, "ToSub_Ist_ID", ToSub_Ist_ID);
        AddPropertyInfo(propertyInfos, "Box_ID", PalletID);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);

        SoapObject obj = (SoapObject) envelope.bodyIn;

        WsResult result = Get_WS_Result(obj);


        return result;
    }

    //手工补打成品标签 非托盘 移库
//    public static WsResult moveProductManualNotPalletArea(long ToIst_ID, long ToSub_Ist_ID, long psID,long lotID,long fromIstID,long fromSubIstID,int qty) {
    public static WsResult moveProductManualNotPalletArea(long ToIst_ID, long ToSub_Ist_ID, long psID,long lotID,int qty) {
        String webMethodName = "op_Product_Manual_Not_Pallet_Move";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        AddPropertyInfo(propertyInfos, "Bu_ID", UserSingleton.get().getUserInfo().getBu_ID());
        AddPropertyInfo(propertyInfos, "Company_ID", UserSingleton.get().getUserInfo().getCompany_ID());
        AddPropertyInfo(propertyInfos, "SenderID", UserSingleton.get().getHRID());
        AddPropertyInfo(propertyInfos, "ToIst_ID", ToIst_ID);
        AddPropertyInfo(propertyInfos, "ToSub_Ist_ID", ToSub_Ist_ID);
        AddPropertyInfo(propertyInfos, "PS_ID", psID);
        AddPropertyInfo(propertyInfos, "LotID", lotID);
//        AddPropertyInfo(propertyInfos, "FromIst_ID", fromIstID);
//        AddPropertyInfo(propertyInfos, "FromSub_Ist_ID", fromSubIstID);
        AddPropertyInfo(propertyInfos, "Qty", qty);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);

        SoapObject obj = (SoapObject) envelope.bodyIn;

        WsResult result = Get_WS_Result(obj);


        return result;
    }

    public static WsResult Get_Item_List_By_Scan_Ist_Subist(String ScanCode) {
        String webMethodName = "Get_Item_List_By_Scan_Ist_Subist";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        AddPropertyInfo(propertyInfos, "HR_ID", UserSingleton.get().getHRID());
        AddPropertyInfo(propertyInfos, "Bu_ID", UserSingleton.get().getUserInfo().getBu_ID());
        AddPropertyInfo(propertyInfos, "ScanCode", ScanCode);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);

        SoapObject obj = (SoapObject) envelope.bodyIn;

        WsResult result = Get_WS_Result(obj);


        return result;
    }

    public static WsResult Get_Item_List_By_Scan_Ist_Subist_Product(String ScanCode) {
        String webMethodName = "Get_Item_List_By_Scan_Ist_Subist_Product";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        AddPropertyInfo(propertyInfos, "HR_ID", UserSingleton.get().getHRID());
        AddPropertyInfo(propertyInfos, "Bu_ID", UserSingleton.get().getUserInfo().getBu_ID());
        AddPropertyInfo(propertyInfos, "ScanCode", ScanCode);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);

        SoapObject obj = (SoapObject) envelope.bodyIn;

        WsResult result = Get_WS_Result(obj);


        return result;
    }

    public static WsResult commitSendGoods(int companyID, int bu_ID, BoxItemEntity boxItemEntity,
                                           String Remark, int WSS_Case, Date DII_Date,List<Long> poiList) {
//        String dii_date = boxItemEntity.get
//        boxItemEntity.getCompany_ID()
        //bu_id决定发生方
        //目前 manulotno为空值 ，暂都用Lotno
        return op_Insert_Supplier_Income_Box(companyID, bu_ID, boxItemEntity.getItem_ID(), boxItemEntity.getIV_ID(),
                boxItemEntity.getLotNo(), boxItemEntity.getLotNo(), boxItemEntity.getSMT_ID(), boxItemEntity.getSMLI_ID(), Remark, WSS_Case, DII_Date,poiList);

//        return op_Insert_Supplier_Income_Box(14,81,42530,172745,"20210923-1","2021-09-23",1202519,"lwf test",3);
    }

    public static WsResult getDownloadUrl() {
//        String webMethodName = "op_Insert_Supplier_Income_Box";
        String webMethodName = "getMobileDownloadUrl";
        ArrayList<PropertyInfo> propertyInfoList = new ArrayList<>();

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfoList, webMethodName);
        if (envelope != null) {
            if (envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
                result.setResult(false);
                return result;
            } else {
                SoapObject obj = (SoapObject) envelope.bodyIn;
                WsResult ws_result = Get_WS_Result(obj);
                return ws_result;
            }
        }

        return null;
    }

    public static WsResult getTestNameList() {
        String webMethodName = "getTestNameList";
        ArrayList<PropertyInfo> propertyInfoList = new ArrayList<>();

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfoList, webMethodName);
        if (envelope != null) {
            if (envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
                result.setResult(false);
                return result;
            } else {
                SoapObject obj = (SoapObject) envelope.bodyIn;
                WsResult ws_result = Get_WS_Result(obj);
                return ws_result;
            }
        }

        return null;
    }

    //手机操作整托返工 托盘 非托盘
    public static WsResult reworkWholeProductPallet(int boxID){
        String webMethodName = "Rework_Whole_Product_Pallet";
        ArrayList<PropertyInfo> propertyInfoList = new ArrayList<>();
        AddPropertyInfo(propertyInfoList, "Box_ID", boxID);
        AddPropertyInfo(propertyInfoList, "Bu_ID", UserSingleton.get().getUserInfo().getBu_ID());
        AddPropertyInfo(propertyInfoList, "HR_ID", UserSingleton.get().getHRID());


        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfoList, webMethodName);
        if (envelope != null) {
            if (envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
                result.setResult(false);
                return result;
            } else {
                SoapObject obj = (SoapObject) envelope.bodyIn;
                WsResult ws_result = Get_WS_Result(obj);
                return ws_result;
            }
        }

        return null;

    }

    //通过扫描成品箱码获取其ERP存储位置
    public static WsResult getProductIstNameByBoxID(int boxID){
        String webMethodName = "Get_Product_Ist_Name_By_BoxID";
        ArrayList<PropertyInfo> propertyInfoList = new ArrayList<>();
        AddPropertyInfo(propertyInfoList, "Box_ID", boxID);
        AddPropertyInfo(propertyInfoList, "Bu_ID", UserSingleton.get().getUserInfo().getBu_ID());


        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfoList, webMethodName);
        if (envelope != null) {
            if (envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
                result.setResult(false);
                return result;
            } else {
                SoapObject obj = (SoapObject) envelope.bodyIn;
                WsResult ws_result = Get_WS_Result(obj);
                return ws_result;
            }
        }

        return null;

    }

    //通过扫描成品手工托盘标签获取其ERP存储位置
    public static WsResult getManuPalletProductIstNameByPalletID(int palletID){
        String webMethodName = "Get_Product_Manu_Pallet_Ist_Name_By_PalletID";
        ArrayList<PropertyInfo> propertyInfoList = new ArrayList<>();
        AddPropertyInfo(propertyInfoList, "Pallet_ID", palletID);
        AddPropertyInfo(propertyInfoList, "Bu_ID", UserSingleton.get().getUserInfo().getBu_ID());


        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfoList, webMethodName);
        if (envelope != null) {
            if (envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
                result.setResult(false);
                return result;
            } else {
                SoapObject obj = (SoapObject) envelope.bodyIn;
                WsResult ws_result = Get_WS_Result(obj);
                return ws_result;
            }
        }

        return null;

    }

    //这个手工非托盘标签，应该是不用获取位置 ，位置信息都为0
    public static WsResult getManuPalletNotProductIstNameByPalletID(int boxID){
        String webMethodName = "Get_Product_Ist_Name_By_BoxID";
        ArrayList<PropertyInfo> propertyInfoList = new ArrayList<>();
        AddPropertyInfo(propertyInfoList, "Box_ID", boxID);
        AddPropertyInfo(propertyInfoList, "Bu_ID", UserSingleton.get().getUserInfo().getBu_ID());


        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfoList, webMethodName);
        if (envelope != null) {
            if (envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
                result.setResult(false);
                return result;
            } else {
                SoapObject obj = (SoapObject) envelope.bodyIn;
                WsResult ws_result = Get_WS_Result(obj);
                return ws_result;
            }
        }

        return null;

    }


    public static WsResult op_Insert_Supplier_Income_Box(int Company_ID, int Bu_ID,
                                                         long Item_ID, long IV_ID, String LotNo,
                                                         String ManuLot, long SMT_ID, long SMLI_ID, String Remark, int WSS_Case, Date DII_Date,List<Long> poiList) {
//        String webMethodName = "op_Insert_Supplier_Income_Box";
//        String webMethodName = "op_Insert_Supplier_Income_Box_For_Mobile_Send_Goods";
        String webMethodName = "op_Insert_Supplier_Income_Box_For_Mobile_Send_Goods_With_POOrder";
        ArrayList<PropertyInfo> propertyInfoList = new ArrayList<>();
        AddPropertyInfo(propertyInfoList, "HR_ID", UserSingleton.get().getHRID());
        AddPropertyInfo(propertyInfoList, "HR_Name", UserSingleton.get().getHRName());
        AddPropertyInfo(propertyInfoList, "Company_ID", Company_ID);
        AddPropertyInfo(propertyInfoList, "Bu_ID", Bu_ID);
//        AddPropertyInfo(propertyInfoList,"Supplier_ID", Supplier_ID );

        AddPropertyInfo(propertyInfoList, "Item_ID", Item_ID);
        AddPropertyInfo(propertyInfoList, "IV_ID", IV_ID);
//        AddPropertyInfo(propertyInfoList,"LotDate",LotDate);
        AddPropertyInfo(propertyInfoList, "LotNo", LotNo);
        AddPropertyInfo(propertyInfoList, "ManuLot", ManuLot);

//        AddPropertyInfo(propertyInfoList,"IBS_Package_Des",IBS_Package_Des);
//        AddPropertyInfo(propertyInfoList,"PackageInfo",PackageInfo);
//        AddPropertyInfo(propertyInfoList,"PackageN",PackageN);
//        AddPropertyInfo(propertyInfoList,"DSII_Qty",DSII_Qty);

//        2024-02-27 解决smt_id和smli_id有时一个没有值的问题
        if (!(SMT_ID > 0)){
            SMT_ID = 0;
        }
        AddPropertyInfo(propertyInfoList, "SMT_ID", SMT_ID);
        if (!(SMLI_ID > 0)){
            SMLI_ID = 0;
        }
        AddPropertyInfo(propertyInfoList, "SMLI_ID", SMLI_ID);
//        AddPropertyInfo(propertyInfoList,"SMM", SMM );
//        AddPropertyInfo(propertyInfoList,"SMT", SMT );
        AddPropertyInfo(propertyInfoList, "Remark", Remark);
        AddPropertyInfo(propertyInfoList, "WSS_Case", WSS_Case);
        AddPropertyInfo(propertyInfoList, "DII_Date", DII_Date);
        //// TODO: 2024/5/23 添加待消耗的订单
        if (poiList != null && poiList.size() > 0){

                //// TODO: 2024/5/24 这里List的type无法处理
//            PropertyInfo propertyInfo = new PropertyInfo();
//            propertyInfo.setName("POI_List");
//            propertyInfo.setValue(poiList);
//            propertyInfo.setType(List<Long>.class);
//            这里就把list转成string，传递
            StringBuilder stringBuilder = new StringBuilder();
            for (int i = 0; i < poiList.size() - 1; i++){
                stringBuilder.append(poiList.get(i) + "");
                stringBuilder.append(",");
            }
            stringBuilder.append(poiList.get(poiList.size() - 1));
//            AddPropertyInfo(propertyInfoList, "POI_List", poiList);
//            AddPropertyInfo(propertyInfoList, "POI_List", stringBuilder.toString());
            AddPropertyInfo(propertyInfoList, "POI_ListString", stringBuilder.toString());
        }

        System.out.println("========================SMT_ID:=" + SMT_ID + "  SMLI_ID=" + SMLI_ID);
        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfoList, webMethodName);
        if (envelope != null) {
            if (envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
                result.setResult(false);
                return result;
            } else {
                SoapObject obj = (SoapObject) envelope.bodyIn;
                WsResult ws_result = Get_WS_Result(obj);
                return ws_result;
            }
        }

        return null;
    }

    //    queryWage(HR_NO As String, queryMonth As String)   phoneName As String, phoneMac As String
    public static WsResult queryWageCount(String HR_NO, String queryMonth) {
        String webMethodName = "queryWageCount";
        ArrayList<PropertyInfo> propertyInfoList = new ArrayList<>();
        AddPropertyInfo(propertyInfoList, "HR_NO", HR_NO);
        AddPropertyInfo(propertyInfoList, "queryMonth", queryMonth);
        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfoList, webMethodName);
        if (envelope != null) {
            if (envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
                result.setResult(false);
                return result;
            } else {
                SoapObject obj = (SoapObject) envelope.bodyIn;
                WsResult ws_result = Get_WS_Result(obj);
                return ws_result;
            }
        }

        return null;
    }

    //    queryWage(HR_NO As String, queryMonth As String)   phoneName As String, phoneMac As String
    public static WsResult queryWageWithRecord(String HR_NO, String queryMonth, String IMEI) {
        String webMethodName = "queryWageWithRecord";
        ArrayList<PropertyInfo> propertyInfoList = new ArrayList<>();
        AddPropertyInfo(propertyInfoList, "HR_NO", HR_NO);
        AddPropertyInfo(propertyInfoList, "queryMonth", queryMonth);
        AddPropertyInfo(propertyInfoList, "phoneName", "Android");
        AddPropertyInfo(propertyInfoList, "phoneMac", IMEI);
        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfoList, webMethodName);
//        SoapSerializationEnvelope envelope = invokeSupplierWS_QueryWage(propertyInfoList, webMethodName);
        if (envelope != null) {
            if (envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
                result.setResult(false);
                return result;
            } else {
                SoapObject obj = (SoapObject) envelope.bodyIn;
                WsResult ws_result = Get_WS_Result(obj);
                return ws_result;
            }
        }

        return null;
    }
    //根据标题，内容，创建简易任务
//    commitSingleTaskFromMobile(HR_ID As Integer, HR_Name As String, executor As Integer, executorName As String, executor_Dep_ID As Integer, taskEndDate As Date, title As String, content As String)

    public static WsResult commitSingleTaskFromMobile(int HR_ID, String HR_Name, int executor, String executorName, int executor_Dep_ID, Date taskEndDate, String title, String content) {
        String webMethodName = "commitSingleTaskFromMobile";
        ArrayList<PropertyInfo> propertyInfoList = new ArrayList<>();
        AddPropertyInfo(propertyInfoList, "HR_ID", HR_ID);
//        AddPropertyInfo(propertyInfos, "HR_ID", UserSingleton.get().getHRID());
//        AddPropertyInfo(propertyInfos, "HR_Name", UserSingleton.get().getHRName());
        AddPropertyInfo(propertyInfoList, "HR_Name", HR_Name);
        AddPropertyInfo(propertyInfoList, "executor", executor);
        AddPropertyInfo(propertyInfoList, "executorName", executorName);
        AddPropertyInfo(propertyInfoList, "executor_Dep_ID", executor_Dep_ID);
        AddPropertyInfo(propertyInfoList, "taskEndDate", taskEndDate);
        AddPropertyInfo(propertyInfoList, "title", title);
        AddPropertyInfo(propertyInfoList, "content", content);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfoList, webMethodName);
        if (envelope != null) {
            if (envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
                result.setResult(false);
                return result;
            } else {
                SoapObject obj = (SoapObject) envelope.bodyIn;
                WsResult ws_result = Get_WS_Result(obj);
                return ws_result;
            }
        }

        return null;
    }

    public static WsResult op_Commit_Work_line_Item_Non_Plan(
            long Item_ID, long IV_ID,
            long LotID, String LotNo,
            long Ist_ID, long Sub_Ist_ID,
            long SMLI_ID, long SMM_ID, long SMT_ID,
            String Qty, String txtEntity, String txtRecord, String Remark, long WC_ID) {

        String webMethodName = "op_Commit_Work_line_Item_Non_Plan";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        PropertyInfo propertyInfo1 = new PropertyInfo();
        propertyInfo1.setName("Bu_ID");
        propertyInfo1.setValue(UserSingleton.get().getUserInfo().getBu_ID());
        propertyInfo1.setType(Integer.class);
        propertyInfos.add(propertyInfo1);
        System.out.println("================================Bu_ID = " + UserSingleton.get().getUserInfo().getBu_ID());

        //// TODO: 2019/12/31 indate
        PropertyInfo propertyInfo2 = new PropertyInfo();
        propertyInfo2.setName("Exer");
        propertyInfo2.setValue(UserSingleton.get().getHRID());
        propertyInfo2.setType(Long.class);
        propertyInfos.add(propertyInfo2);
        System.out.println("================================Exer = " + UserSingleton.get().getHRID());

        PropertyInfo propertyInfo3 = new PropertyInfo();
        propertyInfo3.setName("Item_ID");
        propertyInfo3.setValue(Item_ID);
        propertyInfo3.setType(Long.class);
        propertyInfos.add(propertyInfo3);

        System.out.println("================================Item_ID = " + Item_ID);

        //// TODO: 2019/12/31 wc_id  ?
        PropertyInfo propertyInfo4 = new PropertyInfo();
        propertyInfo4.setName("IV_ID");
        propertyInfo4.setValue(IV_ID);
        propertyInfo4.setType(Long.class);
        propertyInfos.add(propertyInfo4);
        System.out.println("================================IV_ID = " + IV_ID);

        PropertyInfo propertyInfo5 = new PropertyInfo();
        propertyInfo5.setName("LotID");
        propertyInfo5.setValue(LotID);
        propertyInfo5.setType(Long.class);
        propertyInfos.add(propertyInfo5);
        System.out.println("================================LotID = " + LotID);

        PropertyInfo propertyInfo6 = new PropertyInfo();
        propertyInfo6.setName("LotNo");
        propertyInfo6.setValue(LotNo);
        propertyInfo6.setType(String.class);
        propertyInfos.add(propertyInfo6);
        System.out.println("================================LotNo = " + LotNo);
//
        PropertyInfo propertyInfo7 = new PropertyInfo();
        propertyInfo7.setName("Ist_ID");
        propertyInfo7.setValue(Ist_ID);
        propertyInfo7.setType(Long.class);
        propertyInfos.add(propertyInfo7);
        System.out.println("================================Ist_ID = " + Ist_ID);
//
        PropertyInfo propertyInfo8 = new PropertyInfo();
        propertyInfo8.setName("Sub_Ist_ID");
        propertyInfo8.setValue(Sub_Ist_ID);
        propertyInfo8.setType(Long.class);
        propertyInfos.add(propertyInfo8);
        System.out.println("================================Sub_Ist_ID = " + Sub_Ist_ID);


//        long LotID, String LotNo,
//        long Ist_ID, long Sub_Ist_ID,
//        long SMLI_ID, long SMM_ID, long SMT_ID,
//        double Qty, String txtEntity, String txtRecord, String Remark, int WC_ID
        PropertyInfo propertyInfo9 = new PropertyInfo();
        propertyInfo9.setName("SMLI_ID");
        propertyInfo9.setValue(SMLI_ID);
        propertyInfo9.setType(Long.class);
        propertyInfos.add(propertyInfo9);
        System.out.println("================================SMLI_ID = " + SMLI_ID);
//
        PropertyInfo propertyInfo10 = new PropertyInfo();
        propertyInfo10.setName("SMM_ID");
//        propertyInfo10.setValue(subProductItemEntity.getQty());
//        propertyInfo10.setValue(Double.valueOf(subProductItemEntity.getQty()));
//        propertyInfo10.setValue(subProductItemEntity.getQty());
//        propertyInfo10.setType(Double.class);
//        propertyInfo10.setType(Float.class);
        propertyInfo10.setValue(SMM_ID);
        propertyInfo10.setType(Long.class);
        propertyInfos.add(propertyInfo10);
        System.out.println("================================SMM_ID = " + SMM_ID);

//        ManuLotNo , ManuDate As Date,
        // Ist_ID , Remark , Recorder , RecorderName
        PropertyInfo propertyInfo11 = new PropertyInfo();
        propertyInfo11.setName("SMT_ID");
        propertyInfo11.setValue(SMT_ID);
        propertyInfo11.setType(Long.class);
        propertyInfos.add(propertyInfo11);
        System.out.println("================================SMT_ID = " + SMT_ID);


        PropertyInfo propertyInfo16 = new PropertyInfo();
        propertyInfo16.setName("Qty");
//        propertyInfo10.setValue(subProductItemEntity.getQty());
//        propertyInfo10.setValue(Double.valueOf(subProductItemEntity.getQty()));
//        propertyInfo10.setValue(subProductItemEntity.getQty());
//        propertyInfo10.setType(Double.class);
//        propertyInfo10.setType(Float.class);
        propertyInfo16.setValue(Qty);
//        propertyInfo16.setType(Integer.class);
        propertyInfo16.setType(String.class);
        propertyInfos.add(propertyInfo16);
        System.out.println("================================InQty = " + Qty);

//        //// TODO: 2019/12/31 manuDate
        PropertyInfo propertyInfo12 = new PropertyInfo();
        propertyInfo12.setName("txtEntity");
        propertyInfo12.setValue(txtEntity);
        propertyInfo12.setType(String.class);
        propertyInfos.add(propertyInfo12);
        System.out.println("================================txtEntity = " + txtEntity);

        PropertyInfo propertyInfo13 = new PropertyInfo();
        propertyInfo13.setName("txtRecord");
        propertyInfo13.setValue(txtRecord);
        propertyInfo13.setType(String.class);
        propertyInfos.add(propertyInfo13);
        System.out.println("================================txtRecord = " + txtRecord);

        PropertyInfo propertyInfo14 = new PropertyInfo();
        propertyInfo14.setName("Remark");
        propertyInfo14.setValue(Remark);
        propertyInfo14.setType(String.class);
        propertyInfos.add(propertyInfo14);
        System.out.println("================================Remark = " + Remark);

        PropertyInfo propertyInfo15 = new PropertyInfo();
        propertyInfo15.setName("WC_ID");
        propertyInfo15.setValue(WC_ID);
        propertyInfo15.setType(Long.class);
        propertyInfos.add(propertyInfo15);
        System.out.println("================================WC_ID = " + WC_ID);

        PropertyInfo propertyInfo17 = new PropertyInfo();
        propertyInfo17.setName("hrID");
        propertyInfo17.setValue(UserSingleton.get().getHRID());
        propertyInfo17.setType(Integer.class);
        propertyInfos.add(propertyInfo17);
        System.out.println("================================hrID = " + UserSingleton.get().getHRID());


        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        if (envelope != null) {
            if (envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
                result.setResult(false);
                return result;
            } else {
                SoapObject obj = (SoapObject) envelope.bodyIn;
                WsResult ws_result = Get_WS_Result(obj);
                return ws_result;
            }
        }

        return null;

    }

    public static WsResult op_Check_Work_Line_Scan_Item_Barcode_Json(String scanResult) {

        String webMethodName = "op_Check_Work_Line_Scan_Item_Barcode_Json";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
//        PropertyInfo propertyInfo = new PropertyInfo();
//        propertyInfo.setName("Bu_ID");
//        propertyInfo.setValue(UserSingleton.get().getUserInfo().getBu_ID());
//        propertyInfo.setType(Integer.class);
//        propertyInfos.add(propertyInfo);
//
//        PropertyInfo propertyInfo2 = new PropertyInfo();
//        propertyInfo2.setName("X");
//        propertyInfo2.setValue(scanResult);
//        propertyInfo2.setType(String.class);
//        propertyInfos.add(propertyInfo2);

        AddPropertyInfo(propertyInfos, "Bu_ID", UserSingleton.get().getUserInfo().getBu_ID());
        AddPropertyInfo(propertyInfos, "X", scanResult);


//        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
//        SoapObject obj = (SoapObject) envelope.bodyIn;
//        WsResult ws_result = Get_WS_Result(obj);
//        return ws_result;

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;

        WsResult result = getWS_Result(obj);
//     return result ;

//        System.out.println("***************************** obj = " + obj);
//        BoxItemEntity box_item = new BoxItemEntity();
//        if (obj != null) {
//            int count = obj.getPropertyCount();
//            SoapObject obj2;
//            for (int i = 0; i < count; i++) {
//                obj2 = (SoapObject) obj.getProperty(i);
//                box_item.setResult(Boolean.parseBoolean(obj2.getProperty("Result").toString()));
//                if (!box_item.getResult()) {
//                    box_item.setErrorInfo(obj2.getProperty("ErrorInfo").toString());
//                } else {
//                    fill_box_item(box_item, obj2);
//                }
//            }
//        }

//
//        BoxItemEntity box_item = new BoxItemEntity();
//        if (obj != null) {
//            int count = obj.getPropertyCount();
//            SoapObject obj2;
//            for (int i = 0; i < count; i++) {
//                obj2 = (SoapObject) obj.getProperty(i);
//                box_item.setResult(Boolean.parseBoolean(obj2.getProperty("Result").toString()));
//                if (!box_item.getResult()) {
//                    box_item.setErrorInfo(obj2.getProperty("ErrorInfo").toString());
//                } else {
//                    box_item.setDIII_ID(Long.parseLong(obj2.getProperty("DIII_ID").toString()));
//                    box_item.setSMT_ID(Long.parseLong(obj2.getProperty("SMT_ID").toString()));
//                    box_item.setSMM_ID(Long.parseLong(obj2.getProperty("SMM_ID").toString()));
//                    box_item.setSMLI_ID(Long.parseLong(obj2.getProperty("SMLI_ID").toString()));
//                    box_item.setEntityID(Long.parseLong(obj2.getProperty("EntityID").toString()));
//                    box_item.setEntityName(obj2.getProperty("EntityName").toString());
//                    box_item.setLotID(Long.parseLong(obj2.getProperty("LotID").toString()));
//                    //// TODO: 2019/11/27 这里的lotNo 取的是DII里面的manulotNo
//                    box_item.setLotNo(obj2.getProperty("LotNo").toString());
//                    box_item.setItem_ID(Long.parseLong(obj2.getProperty("Item_ID").toString()));
//                    box_item.setIV_ID(Long.parseLong(obj2.getProperty("IV_ID").toString()));
//                    box_item.setItemName(obj2.getProperty("ItemName").toString());
//                    box_item.setQty(Float.parseFloat(obj2.getProperty("Qty").toString()));
//                    box_item.setBu_ID(Integer.parseInt(obj2.getProperty("Bu_ID").toString()));
//                    box_item.setBuName(obj2.getProperty("BuName").toString());
//                    box_item.setBoxName(obj2.getProperty("BoxName").toString());
//                    box_item.setBoxNo(obj2.getProperty("BoxNo").toString());
//
//                }
//
//                //int DataMemberCount = obj2.getPropertyCount();
//                //for (int j=0; j<DataMemberCount;j++){
//                //result.add(Boolean.parseBoolean(obj2.getProperty(j).toString()));
//                //}
//            }
//
//        }
//        return box_item;
        return result;

    }

    public static BoxItemEntity op_Check_Work_Line_Scan_Item_Barcode(String scanResult) {
        String webMethodName = "op_Check_Work_Line_Scan_Item_Barcode";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        PropertyInfo propertyInfo = new PropertyInfo();
//        propertyInfo.setName("Bu_ID");
//        propertyInfo.setValue(UserSingleton.get().getUserInfo().getBu_ID());
//        propertyInfo.setType(Integer.class);
//        propertyInfos.add(propertyInfo);
//
//        PropertyInfo propertyInfo2 = new PropertyInfo();
//        propertyInfo2.setName("X");
//        propertyInfo2.setValue(scanResult);
//        propertyInfo2.setType(String.class);
//        propertyInfos.add(propertyInfo2);

        AddPropertyInfo(propertyInfos, "Bu_ID", UserSingleton.get().getUserInfo().getBu_ID());
        AddPropertyInfo(propertyInfos, "X", scanResult);


//        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
//        SoapObject obj = (SoapObject) envelope.bodyIn;
//        WsResult ws_result = Get_WS_Result(obj);
//        return ws_result;

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;

        BoxItemEntity box_item = new BoxItemEntity();
        if (obj != null) {
            int count = obj.getPropertyCount();
            SoapObject obj2;
            for (int i = 0; i < count; i++) {
                obj2 = (SoapObject) obj.getProperty(i);
                box_item.setResult(Boolean.parseBoolean(obj2.getProperty("Result").toString()));
                if (!box_item.getResult()) {
                    box_item.setErrorInfo(obj2.getProperty("ErrorInfo").toString());
                } else {
                    fill_box_item(box_item, obj2);
                }
            }
        }

//
//        BoxItemEntity box_item = new BoxItemEntity();
//        if (obj != null) {
//            int count = obj.getPropertyCount();
//            SoapObject obj2;
//            for (int i = 0; i < count; i++) {
//                obj2 = (SoapObject) obj.getProperty(i);
//                box_item.setResult(Boolean.parseBoolean(obj2.getProperty("Result").toString()));
//                if (!box_item.getResult()) {
//                    box_item.setErrorInfo(obj2.getProperty("ErrorInfo").toString());
//                } else {
//                    box_item.setDIII_ID(Long.parseLong(obj2.getProperty("DIII_ID").toString()));
//                    box_item.setSMT_ID(Long.parseLong(obj2.getProperty("SMT_ID").toString()));
//                    box_item.setSMM_ID(Long.parseLong(obj2.getProperty("SMM_ID").toString()));
//                    box_item.setSMLI_ID(Long.parseLong(obj2.getProperty("SMLI_ID").toString()));
//                    box_item.setEntityID(Long.parseLong(obj2.getProperty("EntityID").toString()));
//                    box_item.setEntityName(obj2.getProperty("EntityName").toString());
//                    box_item.setLotID(Long.parseLong(obj2.getProperty("LotID").toString()));
//                    //// TODO: 2019/11/27 这里的lotNo 取的是DII里面的manulotNo
//                    box_item.setLotNo(obj2.getProperty("LotNo").toString());
//                    box_item.setItem_ID(Long.parseLong(obj2.getProperty("Item_ID").toString()));
//                    box_item.setIV_ID(Long.parseLong(obj2.getProperty("IV_ID").toString()));
//                    box_item.setItemName(obj2.getProperty("ItemName").toString());
//                    box_item.setQty(Float.parseFloat(obj2.getProperty("Qty").toString()));
//                    box_item.setBu_ID(Integer.parseInt(obj2.getProperty("Bu_ID").toString()));
//                    box_item.setBuName(obj2.getProperty("BuName").toString());
//                    box_item.setBoxName(obj2.getProperty("BoxName").toString());
//                    box_item.setBoxNo(obj2.getProperty("BoxNo").toString());
//
//                }
//
//                //int DataMemberCount = obj2.getPropertyCount();
//                //for (int j=0; j<DataMemberCount;j++){
//                //result.add(Boolean.parseBoolean(obj2.getProperty(j).toString()));
//                //}
//            }
//
//        }
        return box_item;

    }

    private static SoapSerializationEnvelope invokeSupplierWS_Special(ArrayList<PropertyInfo> propertyInfoList, String webMethodName) {
        SoapSerializationEnvelope envelope = null;
        // Create request
        SoapObject soapObject = new SoapObject(NAMESPACE, webMethodName);
        for (PropertyInfo propertyInfo : propertyInfoList) {
            soapObject.addProperty(propertyInfo);
        }

        // Create envelope
        envelope = new SoapSerializationEnvelope(SoapEnvelope.VER11);
        envelope.dotNet = true;
        envelope.bodyOut = soapObject;

        // ============================================================
// ✅ 核心修复：把 MWIssueItemOutParam 注册为 Array 的已知类型
// 这一步告诉 KSOAP2："如果看到 Array，里面的元素是 MWIssueItemOutParam"
        envelope.addMapping(NAMESPACE, "Array", MWIssueItemOutParam.class);
// ============================================================

        envelope.addMapping(NAMESPACE ,"MW_Issue_Item_Out_Param",MWIssueItemOutParam.class);
        // 这一步告诉 KSOAP2："如果看到 MW_Out_ParamList，里面的元素是 MWIssueItemOutParam"
        envelope.addMapping(NAMESPACE, "MW_Out_ParamList", MWIssueItemOutParam.class);
        // Set output SOAP object
        new MarshalDate().register(envelope);
        //// TODO: 6/17/26 这个单独添加
        envelope.setOutputSoapObject(soapObject);

//        // Create HTTP call object
////        Current_Net_Link = "Intranet";
//        if (UserSingleton.get().isCurrentInnerNetLink() || TextUtils.equals(Current_Net_Link,"Intranet")){
//            URL = "http://172.16.1.80:8100/Test_Wss/Service.svc";
//        }
//        HttpTransportSE androidHttpTransport = new HttpTransportSE(URL);


        String finalUrl = UserSingleton.get().isTestEnvironment() ? URL_Test : URL;
        if (UserSingleton.get().isCurrentInnerNetLink() || TextUtils.equals(Current_Net_Link, "Intranet")) {
//            URL = "http://172.16.1.80:8100/Test_Wss/Service.svc";
//            URL = UserSingleton.get().isServerBack() ? "http://172.16.1.24:8100/Test_Wss/Service.svc" : "http://172.16.1.80:8100/Test_Wss/Service.svc";
//            finalUrl = UserSingleton.get().isServerBack() ? "http://172.16.1.24:8100/Test_Wss/Service.svc" : "http://172.16.1.80:8100/Test_Wss/Service.svc";
//            finalUrl = "http://172.16.1.26:8100/Test_Wss/Service.svc";
            finalUrl = UserSingleton.get().isTestEnvironment() ? "http://172.16.1.26:8100/Test_Wss_Test_Environment/Service.svc" : "http://172.16.1.26:8100/Test_Wss/Service.svc";

        } else {
//            finalUrl = UserSingleton.get().isServerBack() ? URL_BackUp : URL;

        }
//        HttpTransportSE androidHttpTransport = new HttpTransportSE(URL);
//        HttpTransportSE androidHttpTransport = new HttpTransportSE(UserSingleton.get().isServerBack()? URL_BackUp : URL );
        HttpTransportSE androidHttpTransport = new HttpTransportSE(finalUrl);


        androidHttpTransport.debug = true;
        try {
            // Invole web service
            androidHttpTransport.call(SOAP_ACTION + webMethodName, envelope);
            // Get the response
            envelope.getResponse();
        } catch (Exception e) {
            e.printStackTrace();
//			resTxt = "Error occured";
//            ToastUtil.showToastLong(e.getMessage());
        }
        return envelope;
    }


    private static SoapSerializationEnvelope invokeSupplierWS(ArrayList<PropertyInfo> propertyInfoList, String webMethodName) {
        return invokeSupplierWS(propertyInfoList, webMethodName, 0);
    }

    private static SoapSerializationEnvelope invokeSupplierWS(ArrayList<PropertyInfo> propertyInfoList,
                                                              String webMethodName, int privateRequestTimeout) {
        SoapSerializationEnvelope envelope = null;
        // Create request
        SoapObject soapObject = new SoapObject(NAMESPACE, webMethodName);
        for (PropertyInfo propertyInfo : propertyInfoList) {
            soapObject.addProperty(propertyInfo);
        }

        // Create envelope
        envelope = new SoapSerializationEnvelope(SoapEnvelope.VER11);
        envelope.dotNet = true;
        envelope.bodyOut = soapObject;

        // Set output SOAP object
        new MarshalDate().register(envelope);
        //// TODO: 6/17/26 这个单独添加
        envelope.setOutputSoapObject(soapObject);

        String finalUrl = UserSingleton.get().isTestEnvironment() ? URL_Test : URL;
        if (UserSingleton.get().isCurrentInnerNetLink() || TextUtils.equals(Current_Net_Link, "Intranet")) {
            finalUrl = UserSingleton.get().isTestEnvironment() ? "http://172.16.1.26:8100/Test_Wss_Test_Environment/Service.svc" : "http://172.16.1.26:8100/Test_Wss/Service.svc";

        } else {
//            finalUrl = UserSingleton.get().isServerBack() ? URL_BackUp : URL;

        }
        boolean upgradeCheck = "CheckMobileUpgradeV2".equals(webMethodName);
        int timeout = privateRequestTimeout > 0 ? privateRequestTimeout : (upgradeCheck ? 8000 : 0);
        HttpTransportSE androidHttpTransport = timeout > 0 ? new HttpTransportSE(finalUrl, timeout) : new HttpTransportSE(finalUrl);
        androidHttpTransport.debug = !upgradeCheck && privateRequestTimeout == 0;
        // Codex by - John - 2026-12-15 - 仓库写操作发包前登记；断网或SOAP故障不解除安装拦截。
        boolean warehouseWrite = webMethodName.regionMatches(true, 0, "op_Commit_", 0, 10)
                || "Handle_MW_Issues_Out_To_Backup_Area".equalsIgnoreCase(webMethodName)
                || webMethodName.matches("(?i)op_CheckInventory_(Save|Complete|Correct|Void|JobAction|BindTask)V3_New");
        String writeKey = warehouseWrite ? UpgradeStateStore.beginWarehouseWrite(webMethodName) : null;
        if (warehouseWrite && writeKey == null) {
            // 仍返回旧接口可读取的Web_Answer；此时没有发出这笔请求。
            SoapObject response = new SoapObject(NAMESPACE, webMethodName + "Response");
            SoapObject answer = new SoapObject(NAMESPACE, webMethodName + "Result");
            answer.addProperty("Result", false);
            answer.addProperty("Info", "");
            answer.addProperty("ErrorInfo", "本次未提交：正在交接安装器或无法保存提交状态，请稍后重试。");
            answer.addProperty("ID", 0);
            response.addSoapObject(answer);
            envelope.bodyIn = response;
            return envelope;
        }
        try {
            androidHttpTransport.call(SOAP_ACTION + webMethodName, envelope);
            envelope.getResponse();
            if (writeKey != null && envelope.bodyIn instanceof SoapObject) {
                WsResult receipt = Get_WS_Result((SoapObject) envelope.bodyIn);
                boolean confirmed = receipt.getResult();
                if (!confirmed && "op_Commit_MW_New_Issue_Item_Improve_Batch4".equals(webMethodName)
                        && !TextUtils.isEmpty(receipt.getInfo())) {
                    // 只有服务端确认本次根本未发金蝶保存的Retry才能解除；Review及TrackingUnavailable不能解除。
                    com.google.gson.JsonObject info = new JsonParser().parse(receipt.getInfo()).getAsJsonObject();
                    confirmed = info.has("RecoveryStatus") && "Retry".equals(info.get("RecoveryStatus").getAsString())
                            && info.has("RetryAllowed") && info.get("RetryAllowed").getAsBoolean();
                }
                if (confirmed) { UpgradeStateStore.finishWarehouseWrite(writeKey); }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return envelope;
    }

    //专门给工资查询使用，避免因为切换服务器而产生各样问题
    private static SoapSerializationEnvelope invokeSupplierWS_QueryWage(ArrayList<PropertyInfo> propertyInfoList, String webMethodName) {
        SoapSerializationEnvelope envelope = null;
        // Create request
        SoapObject soapObject = new SoapObject(NAMESPACE, webMethodName);
        for (PropertyInfo propertyInfo : propertyInfoList) {
            soapObject.addProperty(propertyInfo);
        }

        // Create envelope
        envelope = new SoapSerializationEnvelope(SoapEnvelope.VER11);
        envelope.dotNet = true;
        envelope.bodyOut = soapObject;

        // Set output SOAP object
        envelope.setOutputSoapObject(soapObject);
        new MarshalDate().register(envelope);

        // Create HTTP call object
//        Current_Net_Link = "Intranet";
        if (UserSingleton.get().isCurrentInnerNetLink() || TextUtils.equals(Current_Net_Link, "Intranet")) {
            // TODO: 2021/4/22
            URL = "http://172.16.1.80:8100/WageQueryWeb/Service.svc";
        }
//        HttpTransportSE androidHttpTransport = new HttpTransportSE(URL);
        HttpTransportSE androidHttpTransport = new HttpTransportSE(URL_QueryWage);
        androidHttpTransport.debug = true;
        try {
            // Invole web service
            androidHttpTransport.call(SOAP_ACTION + webMethodName, envelope);
            // Get the response
            envelope.getResponse();
        } catch (Exception e) {
            e.printStackTrace();
//			resTxt = "Error occured";
//            ToastUtil.showToastLong(e.getMessage());
        }
        return envelope;
    }

    private static SoapSerializationEnvelope tempinvokeSupplierWS(ArrayList<PropertyInfo> propertyInfoList, String webMethName, String url) {
        SoapSerializationEnvelope envelope = null;
        // Create request
        SoapObject request = new SoapObject(NAMESPACE, webMethName);
        for (PropertyInfo propertyInfo : propertyInfoList) {
            request.addProperty(propertyInfo);
        }

        // Create envelope
        envelope = new SoapSerializationEnvelope(
                SoapEnvelope.VER11);
        envelope.dotNet = true;
        envelope.bodyOut = request;

        // Set output SOAP object
        envelope.setOutputSoapObject(request);
        new MarshalDate().register(envelope);

        // Create HTTP call object
        HttpTransportSE androidHttpTransport = new HttpTransportSE(url);
        androidHttpTransport.debug = true;

        try {
            // Invole web service todo
            androidHttpTransport.call(SOAP_ACTION + webMethName, envelope);
//            androidHttpTransport.call("http://tempuri.org/ReadApkVersion" + webMethName, envelope);
//            androidHttpTransport.call("http://tempuri.org/" + webMethName, envelope);
            // Get the response
            envelope.getResponse();
        } catch (Exception e) {
            e.printStackTrace();
//			resTxt = "Error occured";
        }

        return envelope;
    }

    public static String getHRName(int id) {
        String result = null;
        String webMethodName = "op_Get_HR_Name";
        ArrayList<PropertyInfo> propertyInfoList = new ArrayList<>();
        PropertyInfo propertyInfo = new PropertyInfo();
        propertyInfo.setName("HR_ID");
        propertyInfo.setValue(id);
        propertyInfo.setType(Integer.class);
        propertyInfoList.add(propertyInfo);
        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfoList, webMethodName);

        SoapPrimitive response = null;
        try {
            response = (SoapPrimitive) envelope.getResponse();
        } catch (SoapFault soapFault) {
            soapFault.printStackTrace();
        }
        if (response != null) {
            result = response.toString();
        }

        return result;
    }


    public static UserInfoEntity getHRName_Bu(int id) {
        String result = null;
        String webMethodName = "op_Get_HR_Name_And_Bu";
        ArrayList<PropertyInfo> propertyInfoList = new ArrayList<>();
        PropertyInfo propertyInfo = new PropertyInfo();
        propertyInfo.setName("HR_ID");
        propertyInfo.setValue(id);
        propertyInfo.setType(Integer.class);
        propertyInfoList.add(propertyInfo);
        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfoList, webMethodName);
        SoapPrimitive response = null;
        UserInfoEntity userInfoEntity = null;
        try {
            response = (SoapPrimitive) envelope.getResponse();
        } catch (SoapFault soapFault) {
            soapFault.printStackTrace();
        }
        if (response != null) {
            result = response.toString();
            Gson gson = new Gson();
            ArrayList<JUser> juseList = new ArrayList<JUser>();
            juseList = gson.fromJson(result, new TypeToken<List<JUser>>() {
            }.getType());
            if (juseList != null) {
                if (juseList.size() >= 1) {
                    //Object o = us.get(0);
                    JUser j = juseList.get(0);
                    userInfoEntity = new UserInfoEntity();
                    userInfoEntity.setHR_ID(j.getHR_ID());
                    userInfoEntity.setHR_Name(j.getHR_Name());
                    userInfoEntity.setBu_ID(j.getBu_ID());
                    userInfoEntity.setBu_Name(j.getBu_Name());
                    userInfoEntity.setCompany_ID(j.getCompany_ID());
                    userInfoEntity.setCompany_Name(j.getCompany_Name());
                }
            }
        }
        return userInfoEntity;
    }

    public static WsResult commitFoodOrderForSmallCanteen(int id, Date foodDate, int commitType) {
//        boolean result = false ;
        String webMethodName = "op_Commit_Food_Order_For_Small_Canteen";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        PropertyInfo propertyInfo = new PropertyInfo();
        propertyInfo.setName("HR_ID");
        propertyInfo.setValue(id);
        propertyInfo.setType(Integer.class);

        PropertyInfo propertyInfo1 = new PropertyInfo();
        propertyInfo1.setName("foodDate");
        propertyInfo1.setValue(foodDate);
        propertyInfo1.setType(Date.class);

        PropertyInfo propertyInfo2 = new PropertyInfo();
        propertyInfo2.setName("commitType");
        propertyInfo2.setValue(commitType);
        propertyInfo2.setType(PropertyInfo.INTEGER_CLASS);

        propertyInfos.add(propertyInfo);
        propertyInfos.add(propertyInfo1);
        propertyInfos.add(propertyInfo2);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;
        WsResult result = new WsResult();
        if (obj != null) {
            int count = obj.getPropertyCount();
            SoapObject obj2 = (SoapObject) obj.getProperty(0);
            result.setResult(Boolean.parseBoolean(obj2.getProperty("Result").toString()));
            result.setErrorInfo(obj2.getProperty("ErrorInfo").toString());

        }

        return result;
    }

    public static boolean getFoodOrder(int id, Date date, int whichFood) {
        boolean result = false;
        String webMethodName = "op_Get_Food_Order";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        PropertyInfo propertyInfo = new PropertyInfo();
        propertyInfo.setName("HR_ID");
        propertyInfo.setValue(id);
        propertyInfo.setType(Integer.class);

        PropertyInfo propertyInfo1 = new PropertyInfo();
        propertyInfo1.setName("FO_Date");
        propertyInfo1.setValue(date);
        propertyInfo1.setType(Date.class);

        PropertyInfo propertyInfo2 = new PropertyInfo();
        propertyInfo2.setName("Which_Food");
        propertyInfo2.setValue(whichFood);
        propertyInfo2.setType(Integer.class);

        propertyInfos.add(propertyInfo);
        propertyInfos.add(propertyInfo1);
        propertyInfos.add(propertyInfo2);


        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapPrimitive response = null;
        try {
            response = (SoapPrimitive) envelope.getResponse();
        } catch (SoapFault soapFault) {
            soapFault.printStackTrace();
        }
        if (response != null) {
            result = Boolean.parseBoolean(response.toString());
        }

        return result;
    }

    public static ArrayList<Boolean> getFoodOrderDay(int id, Date date) {
        ArrayList<Boolean> result = new ArrayList<>();
        String webMethodName = "op_Get_Food_Order_Day";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        PropertyInfo propertyInfo = new PropertyInfo();
        propertyInfo.setName("HR_ID");
        propertyInfo.setValue(id);
        propertyInfo.setType(Integer.class);

        PropertyInfo propertyInfo1 = new PropertyInfo();
        propertyInfo1.setName("FO_Date");
        propertyInfo1.setValue(date);
        propertyInfo1.setType(Date.class);

        propertyInfos.add(propertyInfo);
        propertyInfos.add(propertyInfo1);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;

        if (obj != null) {
            int count = obj.getPropertyCount();
            SoapObject obj2;
            for (int i = 0; i < count; i++) {
                obj2 = (SoapObject) obj.getProperty(i);
                for (int j = 0; j < obj2.getPropertyCount(); j++) {
                    result.add(Boolean.parseBoolean(obj2.getProperty(j).toString()));
                }
            }

        }

        return result;
    }

    public static boolean commitFoodOrder(int id, Date date, int whichFood, boolean eat) {
        boolean result = false;
        String webMethodName = "op_Commit_Food_Order";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        PropertyInfo propertyInfo = new PropertyInfo();
        propertyInfo.setName("HR_ID");
        propertyInfo.setValue(id);
        propertyInfo.setType(Integer.class);

        PropertyInfo propertyInfo1 = new PropertyInfo();
        propertyInfo1.setName("FO_Date");
        propertyInfo1.setValue(date);
        propertyInfo1.setType(Date.class);

        PropertyInfo propertyInfo2 = new PropertyInfo();
        propertyInfo2.setName("Which_Food");
        propertyInfo2.setValue(whichFood);
        propertyInfo2.setType(Integer.class);

        PropertyInfo propertyInfo3 = new PropertyInfo();
        propertyInfo3.setName("Eat");
        propertyInfo3.setValue(eat);
        propertyInfo3.setType(Boolean.class);

        propertyInfos.add(propertyInfo);
        propertyInfos.add(propertyInfo1);
        propertyInfos.add(propertyInfo2);
        propertyInfos.add(propertyInfo3);

        propertyInfos.add(propertyInfo);
        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapPrimitive response = null;
        try {
            response = (SoapPrimitive) envelope.getResponse();
        } catch (SoapFault soapFault) {
            soapFault.printStackTrace();
        }
        if (response != null) {
            result = Boolean.parseBoolean(response.toString());
        }

        return result;
    }

    public static boolean commitFoodOrderDay(int id, Date date, String eat) {
        boolean result = false;
        String webMethodName = "op_Commit_Food_Order_Day_String";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        PropertyInfo propertyInfo = new PropertyInfo();
        propertyInfo.setName("HR_ID");
        propertyInfo.setValue(id);
        propertyInfo.setType(Integer.class);

        PropertyInfo propertyInfo1 = new PropertyInfo();
        propertyInfo1.setName("FO_Date");
        propertyInfo1.setValue(date);
        propertyInfo1.setType(Date.class);

        PropertyInfo propertyInfo2 = new PropertyInfo();
        propertyInfo2.setName("Eat");
        propertyInfo2.setValue(eat);
        propertyInfo2.setType(PropertyInfo.STRING_CLASS);

        propertyInfos.add(propertyInfo);
        propertyInfos.add(propertyInfo1);
        propertyInfos.add(propertyInfo2);


        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;

        if (obj != null) {
            result = Boolean.parseBoolean(obj.toString());
        }

        return result;
    }


    //    public static WsResult Upload_Image_From_Mobile(String ImageName, byte[] bytes) {
//    上传图片到服务器
    public static WsResult Upload_Image_From_Mobile(String ImageName, String uploadString) {
        boolean result = false;
//        String webMethodName = "Upload_Image_From_Mobile";
        String webMethodName = "Upload_Image_From_Mobile_String";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

//        PropertyInfo propertyInfo = new PropertyInfo();
//        propertyInfo.setName("HR_ID");
//        propertyInfo.setValue(UserSingleton.get().getHRID());
//        propertyInfo.setType(Integer.class);
//
//        PropertyInfo propertyInfo1 = new PropertyInfo();
//        propertyInfo1.setName("ImageName");
//        propertyInfo1.setValue(ImageName);
//        propertyInfo1.setType(String.class);
//
//        PropertyInfo propertyInfo2 = new PropertyInfo();
//        propertyInfo2.setName("bytes");
//        propertyInfo2.setValue(bytes);
//        propertyInfo2.setType(byte);
//
//        propertyInfos.add(propertyInfo);
//        propertyInfos.add(propertyInfo1);
//        propertyInfos.add(propertyInfo2);
        AddPropertyInfo(propertyInfos, "HR_ID", UserSingleton.get().getHRID());
        AddPropertyInfo(propertyInfos, "ImageName", ImageName);
//        AddPropertyInfo(propertyInfos, "bytes", bytes);
        AddPropertyInfo(propertyInfos, "UploadString", uploadString);


        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;
        WsResult ws_result = Get_WS_Result(obj);
        return ws_result;
    }

    //从服务器获取图片
    public static WsResult Get_Image_From_Server(int boxID) {
        boolean result = false;
        String webMethodName = "op_Get_Box_Label_ByBoxID";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        AddPropertyInfo(propertyInfos, "Box_ID", boxID);


        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;
        WsResult ws_result = Get_WS_Result(obj);
        return ws_result;
    }

    //成品移库记录查询
//    get_Product_Move_Record(Bu_ID As Integer, Box_ID As Integer, HR_ID As Integer)
    public static WsResult getProductMoveRecord(int boxID) {
        boolean result = false;
        String webMethodName = "get_Product_Move_Record";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        PropertyInfo propertyInfo = new PropertyInfo();
        propertyInfo.setName("Bu_ID");
        propertyInfo.setValue(UserSingleton.get().getUserInfo().getBu_ID());
        propertyInfo.setType(Integer.class);

        PropertyInfo propertyInfo1 = new PropertyInfo();
        propertyInfo1.setName("Box_ID");
        propertyInfo1.setValue(boxID);
        propertyInfo1.setType(Integer.class);


        PropertyInfo propertyInfo3 = new PropertyInfo();
        propertyInfo3.setName("HR_ID");
        propertyInfo3.setValue(UserSingleton.get().getHRID());
        propertyInfo3.setType(Integer.class);

        propertyInfos.add(propertyInfo);
        propertyInfos.add(propertyInfo1);
        propertyInfos.add(propertyInfo3);


        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;
        WsResult ws_result = Get_WS_Result(obj);
        return ws_result;
    }

    //拣货任务
    public static WsResult getPickGoodsData(Date startDate,Date endDate) {
        boolean result = false;
//        String webMethodName = "Get_Pick_Goods_Data_JsonString";
        String webMethodName = "Get_Pick_Goods_Data_JsonString_Improve";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        PropertyInfo propertyInfo = new PropertyInfo();
        propertyInfo.setName("Bu_ID");
        propertyInfo.setValue(UserSingleton.get().getUserInfo().getBu_ID());
        propertyInfo.setType(Integer.class);

        PropertyInfo propertyInfo1 = new PropertyInfo();
        propertyInfo1.setName("SD");
        propertyInfo1.setValue(startDate);
        propertyInfo1.setType(Date.class);

        PropertyInfo propertyInfo2 = new PropertyInfo();
        propertyInfo2.setName("ED");
        propertyInfo2.setValue(endDate);
        propertyInfo2.setType(Date.class);

        PropertyInfo propertyInfo3 = new PropertyInfo();
        propertyInfo3.setName("HR_ID");
        propertyInfo3.setValue(UserSingleton.get().getHRID());
        propertyInfo3.setType(Integer.class);

        propertyInfos.add(propertyInfo);
        propertyInfos.add(propertyInfo1);
        propertyInfos.add(propertyInfo2);
        propertyInfos.add(propertyInfo3);


        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;
        WsResult ws_result = Get_WS_Result(obj);
        return ws_result;
    }

    //拣货任务,加上班次查询
    public static WsResult getPickGoodsDataNewByShift(Date startDate,Date endDate,int shiftMode) {
        boolean result = false;
//        String webMethodName = "Get_Pick_Goods_Data_JsonString_ByShift";
        String webMethodName = "Get_Pick_Goods_Data_JsonString_ByShift_Improve";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        PropertyInfo propertyInfo = new PropertyInfo();
        propertyInfo.setName("Bu_ID");
        propertyInfo.setValue(UserSingleton.get().getUserInfo().getBu_ID());
        propertyInfo.setType(Integer.class);

        PropertyInfo propertyInfo1 = new PropertyInfo();
        propertyInfo1.setName("SD");
        propertyInfo1.setValue(startDate);
        propertyInfo1.setType(Date.class);

        PropertyInfo propertyInfo2 = new PropertyInfo();
        propertyInfo2.setName("ED");
        propertyInfo2.setValue(endDate);
        propertyInfo2.setType(Date.class);

        PropertyInfo propertyInfo3 = new PropertyInfo();
        propertyInfo3.setName("HR_ID");
        propertyInfo3.setValue(UserSingleton.get().getHRID());
        propertyInfo3.setType(Integer.class);

        PropertyInfo propertyInfo4 = new PropertyInfo();
        propertyInfo4.setName("Shift");
        propertyInfo4.setValue(shiftMode);
        propertyInfo4.setType(Integer.class);

        propertyInfos.add(propertyInfo);
        propertyInfos.add(propertyInfo1);
        propertyInfos.add(propertyInfo2);
        propertyInfos.add(propertyInfo3);
        propertyInfos.add(propertyInfo4);


        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;
        WsResult ws_result = Get_WS_Result(obj);
        return ws_result;
    }

    //获取零件标签的相关信息
    public static WsResult getBoxPartAllInfo(String scanCode) {
        String webMethodName = "Get_Box_Part_All_Info";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        PropertyInfo propertyInfo = new PropertyInfo();
        propertyInfo.setName("Bu_ID");
        propertyInfo.setValue(UserSingleton.get().getUserInfo().getBu_ID());
        propertyInfo.setType(Integer.class);

        PropertyInfo propertyInfo1 = new PropertyInfo();
        propertyInfo1.setName("scanCode");
        propertyInfo1.setValue(scanCode);
        propertyInfo1.setType(String.class);

        PropertyInfo propertyInfo2 = new PropertyInfo();
        propertyInfo2.setName("HR_ID");
        propertyInfo2.setValue(UserSingleton.get().getHRID());
        propertyInfo2.setType(Integer.class);

        propertyInfos.add(propertyInfo);
        propertyInfos.add(propertyInfo1);


        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;
        WsResult ws_result = Get_WS_Result(obj);
        return ws_result;
    }

    public static WsResult Upload_File_From_Mobile(String FileName) {
        boolean result = false;
//        String webMethodName = "Upload_Image_From_Mobile";
        String webMethodName = "Upload_File_From_Mobile";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        AddPropertyInfo(propertyInfos, "HR_ID", UserSingleton.get().getHRID());
        AddPropertyInfo(propertyInfos, "FileName", FileName);
//        AddPropertyInfo(propertyInfos, "UploadString", uploadString);


        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;
        WsResult ws_result = Get_WS_Result(obj);
        return ws_result;
    }

    /**
     * created by code-x John
     * start: 2026-05-28 10:16:28 CST
     * end: 2026-05-28 10:16:28 CST
     */
    public static WsResult opLabelGetPrintImage(String labelType, long id) {
        String webMethodName = "op_Label_Get_Print_Image";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        AddPropertyInfo(propertyInfos, "LabelType", labelType);
        AddPropertyInfo(propertyInfos, "ID", id);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        if (envelope == null) {
            return null;
        }
        if (envelope.bodyIn instanceof SoapFault) {
            WsResult result = new WsResult();
            result.setResult(false);
            result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
            return result;
        }
        SoapObject obj = (SoapObject) envelope.bodyIn;
        return Get_WS_Result(obj);
    }


    public static WsResult opGetBatchPrintImageBySMLID(long smlID) {
        String webMethodName = "op_Label_Prepare_Print_Set_By_SML";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        AddPropertyInfo(propertyInfos, "HR_ID", UserSingleton.get().getHRID());
        AddPropertyInfo(propertyInfos, "Bu_ID", UserSingleton.get().getUserInfo().getBu_ID());
        AddPropertyInfo(propertyInfos, "SML_ID", smlID);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        if (envelope == null) {
            return null;
        }
        if (envelope.bodyIn instanceof SoapFault) {
            WsResult result = new WsResult();
            result.setResult(false);
            result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
            return result;
        }
        SoapObject obj = (SoapObject) envelope.bodyIn;
        return Get_WS_Result(obj);
    }

    /**
     * created by code-x John
     * start: 2026-05-28 10:16:28 CST
     * end: 2026-05-28 10:16:28 CST
     */
    public static WsResult opTradeLabelGetPrintImage(String labelType, long id) {
        String webMethodName = "op_Trade_Label_Get_Print_Image";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        AddPropertyInfo(propertyInfos, "LabelType", labelType);
        AddPropertyInfo(propertyInfos, "ID", id);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        if (envelope == null) {
            return null;
        }
        if (envelope.bodyIn instanceof SoapFault) {
            WsResult result = new WsResult();
            result.setResult(false);
            result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
            return result;
        }
        SoapObject obj = (SoapObject) envelope.bodyIn;
        return Get_WS_Result(obj);
    }

    /**
     * created by code-x John
     * start: 2026-05-19 20:06:58 CST
     * end: 2026-05-19 20:06:58 CST
     *
     * VB参考:
     * Function op_Upload_Mobile_Crash_Log(HR_ID As Integer, HR_Name As String,
     *     Crash_File_Name As String, Device_Model As String, SDK_Version As Integer,
     *     Crash_Content As String) As Web_Answer
     */
    public static WsResult opUploadMobileCrashLog(int HR_ID, String HR_Name,
                                                  String Crash_File_Name, String Device_Model,
                                                  int SDK_Version, String Crash_Content) {
        String webMethodName = "op_Upload_Mobile_Crash_Log";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        AddPropertyInfo(propertyInfos, "HR_ID", HR_ID);
        AddPropertyInfo(propertyInfos, "HR_Name", HR_Name);
        AddPropertyInfo(propertyInfos, "Crash_File_Name", Crash_File_Name);
        AddPropertyInfo(propertyInfos, "Device_Model", Device_Model);
        AddPropertyInfo(propertyInfos, "SDK_Version", SDK_Version);
        AddPropertyInfo(propertyInfos, "Crash_Content", Crash_Content);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        if (envelope == null) {
            return null;
        }
        if (envelope.bodyIn instanceof SoapFault) {
            WsResult result = new WsResult();
            result.setResult(false);
            result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
            return result;
        }
        SoapObject obj = (SoapObject) envelope.bodyIn;
        return Get_WS_Result(obj);
    }

    /**
     * created by code-x John
     * start: 2026-05-19 21:08:28 CST
     * end: 2026-05-19 21:08:28 CST
     *
     * VB参考:
     * Function op_Get_Mobile_Crash_Log_List(QueryDate As String, Keyword As String) As Web_Answer
     */
    public static WsResult opGetMobileCrashLogList(String QueryDate, String Keyword) {
        String webMethodName = "op_Get_Mobile_Crash_Log_List";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        AddPropertyInfo(propertyInfos, "QueryDate", QueryDate);
        AddPropertyInfo(propertyInfos, "Keyword", Keyword);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        if (envelope == null) {
            return null;
        }
        if (envelope.bodyIn instanceof SoapFault) {
            WsResult result = new WsResult();
            result.setResult(false);
            result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
            return result;
        }
        SoapObject obj = (SoapObject) envelope.bodyIn;
        return Get_WS_Result(obj);
    }

    /**
     * created by code-x John
     * start: 2026-05-19 21:08:28 CST
     * end: 2026-05-19 21:08:28 CST
     *
     * VB参考:
     * Function op_Get_Mobile_Crash_Log_Content(RelativePath As String) As Web_Answer
     */
    public static WsResult opGetMobileCrashLogContent(String RelativePath) {
        String webMethodName = "op_Get_Mobile_Crash_Log_Content";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        AddPropertyInfo(propertyInfos, "RelativePath", RelativePath);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        if (envelope == null) {
            return null;
        }
        if (envelope.bodyIn instanceof SoapFault) {
            WsResult result = new WsResult();
            result.setResult(false);
            result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
            return result;
        }
        SoapObject obj = (SoapObject) envelope.bodyIn;
        return Get_WS_Result(obj);
    }

    //todo几点疑问  只有get，没有post,delete吗？

    //扫描入库，扫描物料码，来料码
    public static BoxItemEntity op_Check_Commit_DS_Item_Income_Barcode(String X) {
        String webMethodName = "op_Check_Commit_DS_Item_Income_Barcode";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        PropertyInfo propertyInfo = new PropertyInfo();
        propertyInfo.setName("X");
        propertyInfo.setValue(X);
        propertyInfo.setType(String.class);
        propertyInfos.add(propertyInfo);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;
        BoxItemEntity box_item = new BoxItemEntity();
        if (obj != null) {
            int count = obj.getPropertyCount();
            SoapObject obj2;
            for (int i = 0; i < count; i++) {
                obj2 = (SoapObject) obj.getProperty(i);
                box_item.setResult(Boolean.parseBoolean(obj2.getProperty("Result").toString()));
                if (!box_item.getResult()) {
                    box_item.setErrorInfo(obj2.getProperty("ErrorInfo").toString());
                } else {
                    try {
                        box_item.setDIII_ID(Long.parseLong(obj2.getProperty("DIII_ID").toString()));
                        box_item.setSMT_ID(Long.parseLong(obj2.getProperty("SMT_ID").toString()));
                        box_item.setSMM_ID(Long.parseLong(obj2.getProperty("SMM_ID").toString()));
                        box_item.setSMLI_ID(Long.parseLong(obj2.getProperty("SMLI_ID").toString()));
                        box_item.setEntityID(Long.parseLong(obj2.getProperty("EntityID").toString()));
                        if (obj2.getProperty("EntityName") != null) {
                            box_item.setEntityName(obj2.getProperty("EntityName").toString());
                        }

                        box_item.setLotID(Long.parseLong(obj2.getProperty("LotID").toString()));
                        //// TODO: 2019/11/27 这里的lotNo 取的是DII里面的manulotNo
                        if (obj2.getProperty("LotNo") != null) {
                            box_item.setLotNo(obj2.getProperty("LotNo").toString());
                        }
                        box_item.setItem_ID(Long.parseLong(obj2.getProperty("Item_ID").toString()));
                        box_item.setIV_ID(Long.parseLong(obj2.getProperty("IV_ID").toString()));
                        box_item.setItemName(obj2.getProperty("ItemName").toString());
                        box_item.setQty(Float.parseFloat(obj2.getProperty("Qty").toString()));
                        box_item.setBu_ID(Integer.parseInt(obj2.getProperty("Bu_ID").toString()));
                        //// TODO: 2020/4/22 这里先去掉，会报illegal property
//                    obj2.getPropertySafely()
//                    if (obj2.getProperty("Company_ID") != null) {
//                        box_item.setCompany_ID(Integer.parseInt(obj2.getProperty("Company_ID").toString()));
//                    }
                        Object tempObject = obj2.getPropertySafely("Company_ID");
                        if (tempObject != null && !TextUtils.isEmpty(tempObject.toString()) && !TextUtils.equals(tempObject.toString(), "null")) {
                            box_item.setCompany_ID(Integer.parseInt(obj2.getProperty("Company_ID").toString()));
                        }
                        box_item.setBuName(obj2.getProperty("BuName").toString());
                        box_item.setBoxName(obj2.getProperty("BoxName").toString());
                        box_item.setBoxNo(obj2.getProperty("BoxNo").toString());
                        box_item.setIstName(obj2.getProperty("IstName").toString());
                        //2024-08-06判断是否是紧急料,借用这个字段
//                        box_item.setSmlRemark(obj2.getProperty("SMLRemark").toString()) ;
                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                }

                //int DataMemberCount = obj2.getPropertyCount();
                //for (int j=0; j<DataMemberCount;j++){
                //result.add(Boolean.parseBoolean(obj2.getProperty(j).toString()));
                //}
            }

        }

        return box_item;
    }



    /***
     * 涉及马来的入库，包括结算中心，传bu_id
     * @param X
     * @return
     */
    public static BoxItemEntity op_Check_Commit_DS_Item_Income_Barcode_ML(String X) {
        String webMethodName = "op_Check_Commit_DS_Item_Income_Barcode_ML";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        PropertyInfo propertyInfo = new PropertyInfo();
        propertyInfo.setName("X");
        propertyInfo.setValue(X);
        propertyInfo.setType(String.class);
        propertyInfos.add(propertyInfo);

        PropertyInfo propertyInfo1 = new PropertyInfo();
        propertyInfo1.setName("Bu_ID");
        propertyInfo1.setValue(UserSingleton.get().getUserInfo().getBu_ID());
        propertyInfo1.setType(Integer.class);
        propertyInfos.add(propertyInfo1);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;
        BoxItemEntity box_item = new BoxItemEntity();
        if (obj != null) {
            int count = obj.getPropertyCount();
            SoapObject obj2;
            for (int i = 0; i < count; i++) {
                obj2 = (SoapObject) obj.getProperty(i);
                box_item.setResult(Boolean.parseBoolean(obj2.getProperty("Result").toString()));
                if (!box_item.getResult()) {
                    box_item.setErrorInfo(obj2.getProperty("ErrorInfo").toString());
                } else {
                    try {
                        box_item.setDIII_ID(Long.parseLong(obj2.getProperty("DIII_ID").toString()));
                        box_item.setSMT_ID(Long.parseLong(obj2.getProperty("SMT_ID").toString()));
                        box_item.setSMM_ID(Long.parseLong(obj2.getProperty("SMM_ID").toString()));
                        box_item.setSMLI_ID(Long.parseLong(obj2.getProperty("SMLI_ID").toString()));
                        box_item.setEntityID(Long.parseLong(obj2.getProperty("EntityID").toString()));
                        if (obj2.getProperty("EntityName") != null) {
                            box_item.setEntityName(obj2.getProperty("EntityName").toString());
                        }

                        box_item.setLotID(Long.parseLong(obj2.getProperty("LotID").toString()));
                        //// TODO: 2019/11/27 这里的lotNo 取的是DII里面的manulotNo
                        if (obj2.getProperty("LotNo") != null) {
                            box_item.setLotNo(obj2.getProperty("LotNo").toString());
                        }
                        box_item.setItem_ID(Long.parseLong(obj2.getProperty("Item_ID").toString()));
                        box_item.setIV_ID(Long.parseLong(obj2.getProperty("IV_ID").toString()));
                        box_item.setItemName(obj2.getProperty("ItemName").toString());
                        box_item.setQty(Float.parseFloat(obj2.getProperty("Qty").toString()));
                        box_item.setBu_ID(Integer.parseInt(obj2.getProperty("Bu_ID").toString()));
                        //// TODO: 2020/4/22 这里先去掉，会报illegal property
//                    obj2.getPropertySafely()
//                    if (obj2.getProperty("Company_ID") != null) {
//                        box_item.setCompany_ID(Integer.parseInt(obj2.getProperty("Company_ID").toString()));
//                    }
                        Object tempObject = obj2.getPropertySafely("Company_ID");
                        if (tempObject != null && !TextUtils.isEmpty(tempObject.toString()) && !TextUtils.equals(tempObject.toString(), "null")) {
                            box_item.setCompany_ID(Integer.parseInt(obj2.getProperty("Company_ID").toString()));
                        }
                        box_item.setBuName(obj2.getProperty("BuName").toString());
                        box_item.setBoxName(obj2.getProperty("BoxName").toString());
                        box_item.setBoxNo(obj2.getProperty("BoxNo").toString());
                        box_item.setIstName(obj2.getProperty("IstName").toString());
                        //2024-08-06判断是否是紧急料,借用这个字段
//                        box_item.setSmlRemark(obj2.getProperty("SMLRemark").toString()) ;
                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                }

                //int DataMemberCount = obj2.getPropertyCount();
                //for (int j=0; j<DataMemberCount;j++){
                //result.add(Boolean.parseBoolean(obj2.getProperty(j).toString()));
                //}
            }

        }

        return box_item;
    }


    //来料接收，扫描物料码
    public static BoxItemEntity op_Check_Logistics_DS_Item_Income_Barcode(String X) {
        String webMethodName = "op_Check_Logistics_DS_Item_Income_Barcode";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        PropertyInfo propertyInfo = new PropertyInfo();
        propertyInfo.setName("X");
        propertyInfo.setValue(X);
        propertyInfo.setType(String.class);
        propertyInfos.add(propertyInfo);

        PropertyInfo propertyInfo2 = new PropertyInfo();
        propertyInfo2.setName("Bu_ID");
        propertyInfo2.setValue(UserSingleton.get().getUserInfo().getBu_ID());
        propertyInfo2.setType(Integer.class);
        propertyInfos.add(propertyInfo2);



        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;
        BoxItemEntity box_item = new BoxItemEntity();
        if (obj != null) {
            int count = obj.getPropertyCount();
            SoapObject obj2;
            for (int i = 0; i < count; i++) {
                obj2 = (SoapObject) obj.getProperty(i);
                box_item.setResult(Boolean.parseBoolean(obj2.getProperty("Result").toString()));
                if (!box_item.getResult()) {
                    box_item.setErrorInfo(obj2.getProperty("ErrorInfo").toString());
                } else {
                    try {
                        box_item.setDIII_ID(Long.parseLong(obj2.getProperty("DIII_ID").toString()));
                        box_item.setSMT_ID(Long.parseLong(obj2.getProperty("SMT_ID").toString()));
                        box_item.setSMM_ID(Long.parseLong(obj2.getProperty("SMM_ID").toString()));
                        box_item.setSMLI_ID(Long.parseLong(obj2.getProperty("SMLI_ID").toString()));
                        box_item.setEntityID(Long.parseLong(obj2.getProperty("EntityID").toString()));
                        if (obj2.getProperty("EntityName") != null) {
                            box_item.setEntityName(obj2.getProperty("EntityName").toString());
                        }

                        box_item.setLotID(Long.parseLong(obj2.getProperty("LotID").toString()));
                        //// TODO: 2019/11/27 这里的lotNo 取的是DII里面的manulotNo
                        if (obj2.getProperty("LotNo") != null) {
                            box_item.setLotNo(obj2.getProperty("LotNo").toString());
                        }
                        box_item.setItem_ID(Long.parseLong(obj2.getProperty("Item_ID").toString()));
                        box_item.setIV_ID(Long.parseLong(obj2.getProperty("IV_ID").toString()));
                        box_item.setItemName(obj2.getProperty("ItemName").toString());
                        box_item.setQty(Float.parseFloat(obj2.getProperty("Qty").toString()));
                        box_item.setBu_ID(Integer.parseInt(obj2.getProperty("Bu_ID").toString()));
                        //// TODO: 2020/4/22 这里先去掉，会报illegal property
//                    obj2.getPropertySafely()
//                    if (obj2.getProperty("Company_ID") != null) {
//                        box_item.setCompany_ID(Integer.parseInt(obj2.getProperty("Company_ID").toString()));
//                    }
                        Object tempObject = obj2.getPropertySafely("Company_ID");
                        if (tempObject != null && !TextUtils.isEmpty(tempObject.toString()) && !TextUtils.equals(tempObject.toString(), "null")) {
                            box_item.setCompany_ID(Integer.parseInt(obj2.getProperty("Company_ID").toString()));
                        }
                        box_item.setBuName(obj2.getProperty("BuName").toString());
                        box_item.setBoxName(obj2.getProperty("BoxName").toString());
                        box_item.setBoxNo(obj2.getProperty("BoxNo").toString());
                        box_item.setIstName(obj2.getProperty("IstName").toString());
                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                }

                //int DataMemberCount = obj2.getPropertyCount();
                //for (int j=0; j<DataMemberCount;j++){
                //result.add(Boolean.parseBoolean(obj2.getProperty(j).toString()));
                //}
            }

        }

        return box_item;
    }

    public static BoxItemEntity check_Mobile_Send_Goods_Barcode(String X) {
//        String webMethodName = "op_Check_Commit_DS_Item_Income_Barcode";
        String webMethodName = "check_Mobile_Send_Goods_Barcode";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        PropertyInfo propertyInfo = new PropertyInfo();
        propertyInfo.setName("X");
        propertyInfo.setValue(X);
        propertyInfo.setType(String.class);
        propertyInfos.add(propertyInfo);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;
        BoxItemEntity box_item = new BoxItemEntity();
        if (obj != null) {
            int count = obj.getPropertyCount();
            SoapObject obj2;
            for (int i = 0; i < count; i++) {
                obj2 = (SoapObject) obj.getProperty(i);
                box_item.setResult(Boolean.parseBoolean(obj2.getProperty("Result").toString()));
                if (!box_item.getResult()) {
                    box_item.setErrorInfo(obj2.getProperty("ErrorInfo").toString());
                } else {
                    try {
                        box_item.setDIII_ID(Long.parseLong(obj2.getProperty("DIII_ID").toString()));
                        box_item.setSMT_ID(Long.parseLong(obj2.getProperty("SMT_ID").toString()));
                        box_item.setSMM_ID(Long.parseLong(obj2.getProperty("SMM_ID").toString()));
                        box_item.setSMLI_ID(Long.parseLong(obj2.getProperty("SMLI_ID").toString()));
                        box_item.setEntityID(Long.parseLong(obj2.getProperty("EntityID").toString()));
                        if (obj2.getProperty("EntityName") != null) {
                            box_item.setEntityName(obj2.getProperty("EntityName").toString());
                        }

                        box_item.setLotID(Long.parseLong(obj2.getProperty("LotID").toString()));
                        //// TODO: 2019/11/27 这里的lotNo 取的是DII里面的manulotNo
                        if (obj2.getProperty("LotNo") != null) {
                            box_item.setLotNo(obj2.getProperty("LotNo").toString());
                        }
                        if (obj2.getProperty("ManuLotNo") != null) {
                            box_item.setManuLotNo(obj2.getProperty("ManuLotNo").toString());
                        }
                        box_item.setItem_ID(Long.parseLong(obj2.getProperty("Item_ID").toString()));
                        box_item.setIV_ID(Long.parseLong(obj2.getProperty("IV_ID").toString()));
                        box_item.setItemName(obj2.getProperty("ItemName").toString());
                        box_item.setQty(Float.parseFloat(obj2.getProperty("Qty").toString()));
                        box_item.setBu_ID(Integer.parseInt(obj2.getProperty("Bu_ID").toString()));
                        //// TODO: 2020/4/22 这里先去掉，会报illegal property
//                    obj2.getPropertySafely()
//                    if (obj2.getProperty("Company_ID") != null) {
//                        box_item.setCompany_ID(Integer.parseInt(obj2.getProperty("Company_ID").toString()));
//                    }
                        Object tempObject = obj2.getPropertySafely("Company_ID");
                        if (tempObject != null && !TextUtils.isEmpty(tempObject.toString()) && !TextUtils.equals(tempObject.toString(), "null")) {
                            box_item.setCompany_ID(Integer.parseInt(obj2.getProperty("Company_ID").toString()));
                        }
                        box_item.setBuName(obj2.getProperty("BuName").toString());
                        box_item.setBoxName(obj2.getProperty("BoxName").toString());
                        box_item.setBoxNo(obj2.getProperty("BoxNo").toString());
                        box_item.setIstName(obj2.getProperty("IstName").toString());
                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                }

                //int DataMemberCount = obj2.getPropertyCount();
                //for (int j=0; j<DataMemberCount;j++){
                //result.add(Boolean.parseBoolean(obj2.getProperty(j).toString()));
                //}
            }

        }

        return box_item;
    }

    //扫描入库，扫描物料码，来料码
    public static BoxItemEntity op_Check_Commit_Product_Income_Barcode(String X) {
        String webMethodName = "op_Check_Commit_Product_Income_Barcode";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        PropertyInfo propertyInfo = new PropertyInfo();
        propertyInfo.setName("X");
        propertyInfo.setValue(X);
        propertyInfo.setType(String.class);
        propertyInfos.add(propertyInfo);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;
        BoxItemEntity box_item = new BoxItemEntity();
        if (obj != null) {
            int count = obj.getPropertyCount();
            SoapObject obj2;
            for (int i = 0; i < count; i++) {
                obj2 = (SoapObject) obj.getProperty(i);
                box_item.setResult(Boolean.parseBoolean(obj2.getProperty("Result").toString()));
                if (!box_item.getResult()) {
                    box_item.setErrorInfo(obj2.getProperty("ErrorInfo").toString());
                } else {
                    box_item.setDIII_ID(Long.parseLong(obj2.getProperty("DIII_ID").toString()));
                    box_item.setSMT_ID(Long.parseLong(obj2.getProperty("SMT_ID").toString()));
                    box_item.setSMM_ID(Long.parseLong(obj2.getProperty("SMM_ID").toString()));
                    box_item.setSMLI_ID(Long.parseLong(obj2.getProperty("SMLI_ID").toString()));
                    box_item.setEntityID(Long.parseLong(obj2.getProperty("EntityID").toString()));
                    box_item.setEntityName(obj2.getProperty("EntityName").toString());
                    box_item.setLotID(Long.parseLong(obj2.getProperty("LotID").toString()));
                    //// TODO: 2019/11/27 这里的lotNo 取的是DII里面的manulotNo
                    box_item.setLotNo(obj2.getProperty("LotNo").toString());
                    box_item.setItem_ID(Long.parseLong(obj2.getProperty("Item_ID").toString()));
                    box_item.setIV_ID(Long.parseLong(obj2.getProperty("IV_ID").toString()));
                    box_item.setItemName(obj2.getProperty("ItemName").toString());
                    box_item.setQty(Float.parseFloat(obj2.getProperty("Qty").toString()));
                    box_item.setBu_ID(Integer.parseInt(obj2.getProperty("Bu_ID").toString()));
                    box_item.setBuName(obj2.getProperty("BuName").toString());
                    box_item.setBoxName(obj2.getProperty("BoxName").toString());
                    box_item.setBoxNo(obj2.getProperty("BoxNo").toString());

                }

                //int DataMemberCount = obj2.getPropertyCount();
                //for (int j=0; j<DataMemberCount;j++){
                //result.add(Boolean.parseBoolean(obj2.getProperty(j).toString()));
                //}
            }

        }

        return box_item;
    }

    //解析获取库位
    //VB/MT/579807/S/3506/IV/38574/P/T17-1130-1 A0/D/20190619/L/19061903/N/49/Q/114
    public static IstPlaceEntity op_Check_Commit_IST_Barcode(String scanContent) {
        String webMethodName = "op_Check_Commit_IST_Barcode";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        PropertyInfo propertyInfo = new PropertyInfo();
        propertyInfo.setName("X");
        propertyInfo.setValue(scanContent);
        propertyInfo.setType(String.class);
        propertyInfos.add(propertyInfo);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;

        IstPlaceEntity istPlace = new IstPlaceEntity();
        if (obj != null) {
            int count = obj.getPropertyCount();
            SoapObject obj2;
            for (int i = 0; i < count; i++) {
                obj2 = (SoapObject) obj.getProperty(i);
                istPlace.setResult(Boolean.parseBoolean(obj2.getProperty("Result").toString()));
                if (!istPlace.getResult()) {
                    istPlace.setErrorInfo(obj2.getProperty("ErrorInfo").toString());
                } else {
                    istPlace.setIst_ID(Long.parseLong(obj2.getProperty("Ist_ID").toString()));
                    istPlace.setSub_Ist_ID(Long.parseLong(obj2.getProperty("Sub_Ist_ID").toString()));
                    //// TODO: 2019/12/3 IST_Name 是大库对应的数据库字段名，Ist_Name对应的是小区域的？
                    istPlace.setIstName(obj2.getProperty("IstName").toString());
                    istPlace.setBu_ID(Integer.parseInt(obj2.getProperty("Bu_ID").toString()));
                    istPlace.setBuName(obj2.getProperty("BuName").toString());
                }
            }
        }
        return istPlace;
    }

    //物流接收地址码
    public static IstPlaceEntity op_Check_Logistics_IST_Barcode(String scanContent) {
        String webMethodName = "op_Check_Logistics_IST_Barcode";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        PropertyInfo propertyInfo = new PropertyInfo();
        propertyInfo.setName("X");
        propertyInfo.setValue(scanContent);
        propertyInfo.setType(String.class);
        propertyInfos.add(propertyInfo);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;

        IstPlaceEntity istPlace = new IstPlaceEntity();
        if (obj != null) {
            int count = obj.getPropertyCount();
            SoapObject obj2;
            for (int i = 0; i < count; i++) {
                obj2 = (SoapObject) obj.getProperty(i);
                istPlace.setResult(Boolean.parseBoolean(obj2.getProperty("Result").toString()));
                if (!istPlace.getResult()) {
                    istPlace.setErrorInfo(obj2.getProperty("ErrorInfo").toString());
                } else {
                    istPlace.setIst_ID(Long.parseLong(obj2.getProperty("Ist_ID").toString()));
                    istPlace.setSub_Ist_ID(Long.parseLong(obj2.getProperty("Sub_Ist_ID").toString()));
                    //// TODO: 2019/12/3 IST_Name 是大库对应的数据库字段名，Ist_Name对应的是小区域的？
                    istPlace.setIstName(obj2.getProperty("IstName").toString());
                    istPlace.setBu_ID(Integer.parseInt(obj2.getProperty("Bu_ID").toString()));
                    istPlace.setBuName(obj2.getProperty("BuName").toString());
                }
            }
        }
        return istPlace;
    }

    public static WsResult getProductSuggestAreaName(int Bu_ID, int Box_ID){
        String webMethodName = "Get_Product_SuggestArea";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        PropertyInfo propertyInfo = new PropertyInfo();
        propertyInfo.setName("Bu_ID");
        propertyInfo.setValue(Bu_ID);
        propertyInfo.setType(Integer.class);
        propertyInfos.add(propertyInfo);

        PropertyInfo propertyInfo2 = new PropertyInfo();
        propertyInfo2.setName("Box_ID");
        propertyInfo2.setValue(Box_ID );
        propertyInfo2.setType(Integer.class);
        propertyInfos.add(propertyInfo2);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;
        WsResult ws_result = Get_WS_Result(obj);
        return ws_result;
    }

    public static WsResult getProductPalletRemark(int Bu_ID, int Box_ID){
//        Get_Pallet_Remark_For_Product_Move(HR_ID As Integer, Box_ID As Long, Bu_ID As Integer)
        String webMethodName = "Get_Pallet_Remark_For_Product_Move";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        PropertyInfo propertyInfo = new PropertyInfo();
        propertyInfo.setName("HR_ID");
        propertyInfo.setValue(UserSingleton.get().getHRID());
        propertyInfo.setType(Integer.class);
        propertyInfos.add(propertyInfo);

        PropertyInfo propertyInfo1 = new PropertyInfo();
        propertyInfo1.setName("Bu_ID");
        propertyInfo1.setValue(Bu_ID);
        propertyInfo1.setType(Integer.class);
        propertyInfos.add(propertyInfo1);

        PropertyInfo propertyInfo2 = new PropertyInfo();
        propertyInfo2.setName("Box_ID");
        propertyInfo2.setValue(Box_ID );
//        propertyInfo2.setType(Long.class);
        propertyInfo2.setType(Integer.class);
        propertyInfos.add(propertyInfo2);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;
        WsResult ws_result = Get_WS_Result(obj);
        return ws_result;
    }

    public static WsResult getProductInJudgeAlarm(int Bu_ID, int Box_ID){
//        judge_Product_In_Is_Alarm(Bu_ID As Integer, PS_ID As Integer)(Bu_ID As Integer, PS_ID As Integer)
        String webMethodName = "judge_Product_In_Is_Alarm";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        PropertyInfo propertyInfo = new PropertyInfo();
        propertyInfo.setName("Bu_ID");
        propertyInfo.setValue(Bu_ID);
        propertyInfo.setType(Integer.class);
        propertyInfos.add(propertyInfo);

        PropertyInfo propertyInfo2 = new PropertyInfo();
//        传ps_id，不易获取
        propertyInfo2.setName("Box_ID");
        propertyInfo2.setValue(Box_ID );
        propertyInfo2.setType(Integer.class);
        propertyInfos.add(propertyInfo2);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;
        WsResult ws_result = Get_WS_Result(obj);
        return ws_result;
    }

    public static WsResult getTransferScanContent(int Bu_ID, int HR_ID,String Content){
        String webMethodName = "Get_Scan_Content";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        PropertyInfo propertyInfo = new PropertyInfo();
        propertyInfo.setName("Bu_ID");
        propertyInfo.setValue(Bu_ID);
        propertyInfo.setType(Integer.class);
        propertyInfos.add(propertyInfo);

        PropertyInfo propertyInfo1 = new PropertyInfo();
        propertyInfo1.setName("HR_ID");
        propertyInfo1.setValue(HR_ID);
        propertyInfo1.setType(Integer.class);
        propertyInfos.add(propertyInfo1);

        PropertyInfo propertyInfo2 = new PropertyInfo();
        propertyInfo2.setName("Content");
        propertyInfo2.setValue(Content );
        propertyInfo2.setType(String.class);
        propertyInfos.add(propertyInfo2);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;
        WsResult ws_result = Get_WS_Result(obj);
        return ws_result;
    }

    public static WsResult getShouldStartSelfSendGoods(int Bu_ID){
        String webMethodName = "Get_Self_Send_Goods_By_Order_Status";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        PropertyInfo propertyInfo = new PropertyInfo();
        propertyInfo.setName("Bu_ID");
        propertyInfo.setValue(Bu_ID);
        propertyInfo.setType(Integer.class);
        propertyInfos.add(propertyInfo);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;
        WsResult ws_result = Get_WS_Result(obj);
        return ws_result;
    }

    public static WsResult getIsAlarmItem(int Bu_ID,int itemID){
        String webMethodName = "judge_Is_Alarm_Item";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        PropertyInfo propertyInfo = new PropertyInfo();
        propertyInfo.setName("Bu_ID");
        propertyInfo.setValue(Bu_ID);
        propertyInfo.setType(Integer.class);
        propertyInfos.add(propertyInfo);

        PropertyInfo propertyInfo1 = new PropertyInfo();
        propertyInfo1.setName("Item_ID");
        propertyInfo1.setValue(itemID);
        propertyInfo1.setType(Integer.class);
        propertyInfos.add(propertyInfo1);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;
        WsResult ws_result = Get_WS_Result(obj);
        return ws_result;
    }


    public static WsResult getPOISelfBuForSendGoods(int toBu_ID, long ivID, int fromBu_ID){
        String webMethodName = "Get_POI_Self_Bu_For_Send_Goods";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        PropertyInfo propertyInfo = new PropertyInfo();
        propertyInfo.setName("HR_ID");
        propertyInfo.setValue(UserSingleton.get().getHRID());
        propertyInfo.setType(Integer.class);
        propertyInfos.add(propertyInfo);

        PropertyInfo propertyInfo2 = new PropertyInfo();
        propertyInfo2.setName("ToBu_ID");
        propertyInfo2.setValue(toBu_ID );
        propertyInfo2.setType(Integer.class);
        propertyInfos.add(propertyInfo2);

        PropertyInfo propertyInfo3 = new PropertyInfo();
        propertyInfo3.setName("IV_ID");
        propertyInfo3.setValue(ivID);
        propertyInfo3.setType(Long.class);
        propertyInfos.add(propertyInfo3);

        PropertyInfo propertyInfo4 = new PropertyInfo();
        propertyInfo4.setName("FromBu_ID");
        propertyInfo4.setValue(fromBu_ID);
        propertyInfo4.setType(Integer.class);
        propertyInfos.add(propertyInfo4);



        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;
        WsResult ws_result = Get_WS_Result(obj);
        return ws_result;
    }

    //将物料入相应的库,零部件账
    public static WsResult op_Commit_DS_Item_Income_To_Warehouse(BoxItemEntity box_item, String scan_code) {
        String webMethodName = "op_Commit_DS_Item_Income_To_Warehouse";
        System.out.println("=======================================  op_Commit_DS_Item_Income_To_Warehouse");
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        PropertyInfo propertyInfo = new PropertyInfo();
        propertyInfo.setName("SenderID");
//        propertyInfo.setValue(UserInfoEntity.ID);
        propertyInfo.setValue(UserSingleton.get().getHRID());
        propertyInfo.setType(Integer.class);
        propertyInfos.add(propertyInfo);

        PropertyInfo propertyInfo2 = new PropertyInfo();
        propertyInfo2.setName("DIII_ID");
        propertyInfo2.setValue(box_item.getDIII_ID());
        System.out.println("======================================= diii_id =  " + box_item.getDIII_ID());
        propertyInfo2.setType(Long.class);
        propertyInfos.add(propertyInfo2);

        PropertyInfo propertyInfo3 = new PropertyInfo();
        propertyInfo3.setName("Ist_ID");
        propertyInfo3.setValue(box_item.getIst_ID());
        System.out.println("======================================= Ist_ID =  " + box_item.getIst_ID());
        propertyInfo3.setType(Long.class);
        propertyInfos.add(propertyInfo3);

        PropertyInfo propertyInfo4 = new PropertyInfo();
        propertyInfo4.setName("Sub_Ist_ID");
        propertyInfo4.setValue(box_item.getSub_Ist_ID());
        System.out.println("======================================= Sub_Ist_ID =  " + box_item.getSub_Ist_ID());
        propertyInfo4.setType(Long.class);
        propertyInfos.add(propertyInfo4);

        PropertyInfo propertyInfo5 = new PropertyInfo();
        propertyInfo5.setName("Bu_ID");
        propertyInfo5.setValue(UserSingleton.get().getUserInfo().getBu_ID());
        System.out.println("======================================= Bu_ID =  " + UserSingleton.get().getUserInfo().getBu_ID());
        propertyInfo5.setType(Integer.class);
        propertyInfos.add(propertyInfo5);

        PropertyInfo propertyInfo6 = new PropertyInfo();
        propertyInfo6.setName("HR_Name");
        propertyInfo6.setValue(UserSingleton.get().getHRName());
        System.out.println("======================================= HR_Name =  " + UserSingleton.get().getHRName());
        propertyInfo6.setType(String.class);
        propertyInfos.add(propertyInfo6);

        PropertyInfo propertyInfo7 = new PropertyInfo();
        propertyInfo7.setName("Scan_Code");
        propertyInfo7.setValue(scan_code);
        System.out.println("======================================= Scan_Code =  " + scan_code);
        propertyInfo7.setType(String.class);
        propertyInfos.add(propertyInfo7);

        PropertyInfo propertyInfo8 = new PropertyInfo();
        propertyInfo8.setName("Item_ID");
        propertyInfo8.setValue(box_item.getItem_ID());
        System.out.println("======================================= Item_ID =  " + box_item.getItem_ID());
        propertyInfo8.setType(Integer.class);
        propertyInfos.add(propertyInfo8);

        //todo
//        PropertyInfo propertyInfo5 = new PropertyInfo();
//        propertyInfo4.setName("SQL");
//        propertyInfo4.setValue(sql );
//        propertyInfo4.setType(String.class);
//        propertyInfos.add(propertyInfo5);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;
        WsResult ws_result = Get_WS_Result(obj);
        return ws_result;

    }

    //将物料入相应的库,零部件账
    public static WsResult op_Commit_DS_Item_Income_To_Warehouse_With_POOrder(BoxItemEntity box_item, String scan_code, StockInPurchaseOrderBean purchaseOrderBean) {
        String webMethodName = "op_Commit_DS_Item_Income_To_Warehouse_With_POOrder";
        System.out.println("=======================================  op_Commit_DS_Item_Income_To_Warehouse");
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        PropertyInfo propertyInfo = new PropertyInfo();
        propertyInfo.setName("SenderID");
//        propertyInfo.setValue(UserInfoEntity.ID);
        propertyInfo.setValue(UserSingleton.get().getHRID());
        propertyInfo.setType(Integer.class);
        propertyInfos.add(propertyInfo);

        PropertyInfo propertyInfo2 = new PropertyInfo();
        propertyInfo2.setName("DIII_ID");
        propertyInfo2.setValue(box_item.getDIII_ID());
        System.out.println("======================================= diii_id =  " + box_item.getDIII_ID());
        propertyInfo2.setType(Long.class);
        propertyInfos.add(propertyInfo2);

        PropertyInfo propertyInfo3 = new PropertyInfo();
        propertyInfo3.setName("Ist_ID");
        propertyInfo3.setValue(box_item.getIst_ID());
        System.out.println("======================================= Ist_ID =  " + box_item.getIst_ID());
        propertyInfo3.setType(Long.class);
        propertyInfos.add(propertyInfo3);

        PropertyInfo propertyInfo4 = new PropertyInfo();
        propertyInfo4.setName("Sub_Ist_ID");
        propertyInfo4.setValue(box_item.getSub_Ist_ID());
        System.out.println("======================================= Sub_Ist_ID =  " + box_item.getSub_Ist_ID());
        propertyInfo4.setType(Long.class);
        propertyInfos.add(propertyInfo4);

        PropertyInfo propertyInfo5 = new PropertyInfo();
        propertyInfo5.setName("Bu_ID");
        propertyInfo5.setValue(UserSingleton.get().getUserInfo().getBu_ID());
        System.out.println("======================================= Bu_ID =  " + UserSingleton.get().getUserInfo().getBu_ID());
        propertyInfo5.setType(Integer.class);
        propertyInfos.add(propertyInfo5);

        PropertyInfo propertyInfo6 = new PropertyInfo();
        propertyInfo6.setName("HR_Name");
        propertyInfo6.setValue(UserSingleton.get().getHRName());
        System.out.println("======================================= HR_Name =  " + UserSingleton.get().getHRName());
        propertyInfo6.setType(String.class);
        propertyInfos.add(propertyInfo6);

        PropertyInfo propertyInfo7 = new PropertyInfo();
        propertyInfo7.setName("Scan_Code");
        propertyInfo7.setValue(scan_code);
        System.out.println("======================================= Scan_Code =  " + scan_code);
        propertyInfo7.setType(String.class);
        propertyInfos.add(propertyInfo7);

        PropertyInfo propertyInfo8 = new PropertyInfo();
        propertyInfo8.setName("Item_ID");
        propertyInfo8.setValue(box_item.getItem_ID());
        System.out.println("======================================= Item_ID =  " + box_item.getItem_ID());
        propertyInfo8.setType(Integer.class);
        propertyInfos.add(propertyInfo8);

        PropertyInfo propertyInfo9 = new PropertyInfo();
        propertyInfo9.setName("POI_ID");
        propertyInfo9.setValue(purchaseOrderBean.getPOIID());
        System.out.println("======================================= POI_ID =  " + purchaseOrderBean.getPOIID());
        propertyInfo9.setType(Integer.class);
        propertyInfos.add(propertyInfo9);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;
        WsResult ws_result = Get_WS_Result(obj);
        return ws_result;

    }

    //将物料入相应的库,零部件账
    public static WsResult op_Commit_DS_Item_Income_To_Warehouse_With_POI_ID(BoxItemEntity box_item, String scan_code, int poiID) {
        String webMethodName = "op_Commit_DS_Item_Income_To_Warehouse_With_POOrder";
        System.out.println("=======================================  op_Commit_DS_Item_Income_To_Warehouse");
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        PropertyInfo propertyInfo = new PropertyInfo();
        propertyInfo.setName("SenderID");
//        propertyInfo.setValue(UserInfoEntity.ID);
        propertyInfo.setValue(UserSingleton.get().getHRID());
        propertyInfo.setType(Integer.class);
        propertyInfos.add(propertyInfo);

        PropertyInfo propertyInfo2 = new PropertyInfo();
        propertyInfo2.setName("DIII_ID");
        propertyInfo2.setValue(box_item.getDIII_ID());
        System.out.println("======================================= diii_id =  " + box_item.getDIII_ID());
        propertyInfo2.setType(Long.class);
        propertyInfos.add(propertyInfo2);

        PropertyInfo propertyInfo3 = new PropertyInfo();
        propertyInfo3.setName("Ist_ID");
        propertyInfo3.setValue(box_item.getIst_ID());
        System.out.println("======================================= Ist_ID =  " + box_item.getIst_ID());
        propertyInfo3.setType(Long.class);
        propertyInfos.add(propertyInfo3);

        PropertyInfo propertyInfo4 = new PropertyInfo();
        propertyInfo4.setName("Sub_Ist_ID");
        propertyInfo4.setValue(box_item.getSub_Ist_ID());
        System.out.println("======================================= Sub_Ist_ID =  " + box_item.getSub_Ist_ID());
        propertyInfo4.setType(Long.class);
        propertyInfos.add(propertyInfo4);

        PropertyInfo propertyInfo5 = new PropertyInfo();
        propertyInfo5.setName("Bu_ID");
        propertyInfo5.setValue(UserSingleton.get().getUserInfo().getBu_ID());
        System.out.println("======================================= Bu_ID =  " + UserSingleton.get().getUserInfo().getBu_ID());
        propertyInfo5.setType(Integer.class);
        propertyInfos.add(propertyInfo5);

        PropertyInfo propertyInfo6 = new PropertyInfo();
        propertyInfo6.setName("HR_Name");
        propertyInfo6.setValue(UserSingleton.get().getHRName());
        System.out.println("======================================= HR_Name =  " + UserSingleton.get().getHRName());
        propertyInfo6.setType(String.class);
        propertyInfos.add(propertyInfo6);

        PropertyInfo propertyInfo7 = new PropertyInfo();
        propertyInfo7.setName("Scan_Code");
        propertyInfo7.setValue(scan_code);
        System.out.println("======================================= Scan_Code =  " + scan_code);
        propertyInfo7.setType(String.class);
        propertyInfos.add(propertyInfo7);

        PropertyInfo propertyInfo8 = new PropertyInfo();
        propertyInfo8.setName("Item_ID");
        propertyInfo8.setValue(box_item.getItem_ID());
        System.out.println("======================================= Item_ID =  " + box_item.getItem_ID());
        propertyInfo8.setType(Integer.class);
        propertyInfos.add(propertyInfo8);

        PropertyInfo propertyInfo9 = new PropertyInfo();
        propertyInfo9.setName("POI_ID");
        propertyInfo9.setValue(poiID);
//        System.out.println("======================================= POI_ID =  " + purchaseOrderBean.getPOIID());
        propertyInfo9.setType(Integer.class);
        propertyInfos.add(propertyInfo9);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;
        WsResult ws_result = Get_WS_Result(obj);
        return ws_result;

    }

    // created by code-x John
    // start: 2026-05-16 10:41:05 CST
    // end: 2026-05-16 10:41:05 CST
    public static WsResult opCommitDsItemIncomeToWarehouseZhuanKou(BoxItemEntity boxItem, String scanCode) {
        String webMethodName = "op_Commit_DS_Item_Income_To_Warehouse_ZhuanKou";
        System.out.println("=======================================  op_Commit_DS_Item_Income_To_Warehouse_ZhuanKou");
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        PropertyInfo propertyInfo = new PropertyInfo();
        propertyInfo.setName("SenderID");
        propertyInfo.setValue((long) UserSingleton.get().getHRID());
        propertyInfo.setType(Long.class);
        propertyInfos.add(propertyInfo);

        PropertyInfo propertyInfo2 = new PropertyInfo();
        propertyInfo2.setName("DIII_ID");
        propertyInfo2.setValue(boxItem.getDIII_ID());
        propertyInfo2.setType(Long.class);
        propertyInfos.add(propertyInfo2);

        PropertyInfo propertyInfo3 = new PropertyInfo();
        propertyInfo3.setName("Ist_ID");
        propertyInfo3.setValue(boxItem.getIst_ID());
        propertyInfo3.setType(Long.class);
        propertyInfos.add(propertyInfo3);

        PropertyInfo propertyInfo4 = new PropertyInfo();
        propertyInfo4.setName("Sub_Ist_ID");
        propertyInfo4.setValue(boxItem.getSub_Ist_ID());
        propertyInfo4.setType(Long.class);
        propertyInfos.add(propertyInfo4);

        PropertyInfo propertyInfo5 = new PropertyInfo();
        propertyInfo5.setName("Bu_ID");
        propertyInfo5.setValue(UserSingleton.get().getUserInfo().getBu_ID());
        propertyInfo5.setType(Integer.class);
        propertyInfos.add(propertyInfo5);

        PropertyInfo propertyInfo6 = new PropertyInfo();
        propertyInfo6.setName("HR_Name");
        propertyInfo6.setValue(UserSingleton.get().getHRName());
        propertyInfo6.setType(String.class);
        propertyInfos.add(propertyInfo6);

        PropertyInfo propertyInfo7 = new PropertyInfo();
        propertyInfo7.setName("Scan_Code");
        propertyInfo7.setValue(scanCode);
        propertyInfo7.setType(String.class);
        propertyInfos.add(propertyInfo7);

        PropertyInfo propertyInfo8 = new PropertyInfo();
        propertyInfo8.setName("Item_ID");
        propertyInfo8.setValue((int) boxItem.getItem_ID());
        propertyInfo8.setType(Integer.class);
        propertyInfos.add(propertyInfo8);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;
        return Get_WS_Result(obj);
    }

    //将物料入相应的库,零部件账
    public static WsResult op_Commit_DS_Item_Income_To_Warehouse_With_Date(BoxItemEntity box_item, String scan_code, Date selectedDate) {
        String webMethodName = "op_Commit_DS_Item_Income_To_Warehouse_With_Date";
        System.out.println("=======================================  op_Commit_DS_Item_Income_To_Warehouse_With_Date");
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        PropertyInfo propertyInfo = new PropertyInfo();
        propertyInfo.setName("SenderID");
//        propertyInfo.setValue(UserInfoEntity.ID);
        propertyInfo.setValue(UserSingleton.get().getHRID());
        propertyInfo.setType(Integer.class);
        propertyInfos.add(propertyInfo);

        PropertyInfo propertyInfo2 = new PropertyInfo();
        propertyInfo2.setName("DIII_ID");
        propertyInfo2.setValue(box_item.getDIII_ID());
        System.out.println("======================================= diii_id =  " + box_item.getDIII_ID());
        propertyInfo2.setType(Long.class);
        propertyInfos.add(propertyInfo2);

        PropertyInfo propertyInfo3 = new PropertyInfo();
        propertyInfo3.setName("Ist_ID");
        propertyInfo3.setValue(box_item.getIst_ID());
        System.out.println("======================================= Ist_ID =  " + box_item.getIst_ID());
        propertyInfo3.setType(Long.class);
        propertyInfos.add(propertyInfo3);

        PropertyInfo propertyInfo4 = new PropertyInfo();
        propertyInfo4.setName("Sub_Ist_ID");
        propertyInfo4.setValue(box_item.getSub_Ist_ID());
        System.out.println("======================================= Sub_Ist_ID =  " + box_item.getSub_Ist_ID());
        propertyInfo4.setType(Long.class);
        propertyInfos.add(propertyInfo4);

        PropertyInfo propertyInfo5 = new PropertyInfo();
        propertyInfo5.setName("Bu_ID");
        propertyInfo5.setValue(UserSingleton.get().getUserInfo().getBu_ID());
        System.out.println("======================================= Bu_ID =  " + UserSingleton.get().getUserInfo().getBu_ID());
        propertyInfo5.setType(Integer.class);
        propertyInfos.add(propertyInfo5);

        PropertyInfo propertyInfo6 = new PropertyInfo();
        propertyInfo6.setName("HR_Name");
        propertyInfo6.setValue(UserSingleton.get().getHRName());
        System.out.println("======================================= HR_Name =  " + UserSingleton.get().getHRName());
        propertyInfo6.setType(String.class);
        propertyInfos.add(propertyInfo6);

        PropertyInfo propertyInfo7 = new PropertyInfo();
        propertyInfo7.setName("Scan_Code");
        propertyInfo7.setValue(scan_code);
        System.out.println("======================================= Scan_Code =  " + scan_code);
        propertyInfo7.setType(String.class);
        propertyInfos.add(propertyInfo7);

        PropertyInfo propertyInfo8 = new PropertyInfo();
        propertyInfo8.setName("Item_ID");
        propertyInfo8.setValue(box_item.getItem_ID());
        System.out.println("======================================= Item_ID =  " + box_item.getItem_ID());
        propertyInfo8.setType(Integer.class);
        propertyInfos.add(propertyInfo8);

        PropertyInfo propertyInfo9 = new PropertyInfo();
        propertyInfo9.setName("AppointDate");
        propertyInfo9.setValue(selectedDate);
        System.out.println("======================================= AppointDate =  " + selectedDate.toString());
        propertyInfo9.setType(Date.class);
        propertyInfos.add(propertyInfo9);

        //todo
//        PropertyInfo propertyInfo5 = new PropertyInfo();
//        propertyInfo4.setName("SQL");
//        propertyInfo4.setValue(sql );
//        propertyInfo4.setType(String.class);
//        propertyInfos.add(propertyInfo5);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;
        WsResult ws_result = Get_WS_Result(obj);
        return ws_result;

    }


    //将物料入相应的库,零部件账
    public static WsResult op_Commit_Item_To_Logistics_Warehouse(BoxItemEntity box_item, String scan_code) {
        String webMethodName = "op_Commit_Item_To_Logistics_Warehouse";
        System.out.println("=======================================  op_Commit_Item_To_Logistics_Warehouse");
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        PropertyInfo propertyInfo = new PropertyInfo();
        propertyInfo.setName("SenderID");
//        propertyInfo.setValue(UserInfoEntity.ID);
        propertyInfo.setValue(UserSingleton.get().getHRID());
        propertyInfo.setType(Integer.class);
        propertyInfos.add(propertyInfo);

        PropertyInfo propertyInfo2 = new PropertyInfo();
        propertyInfo2.setName("DIII_ID");
        propertyInfo2.setValue(box_item.getDIII_ID());
        System.out.println("======================================= diii_id =  " + box_item.getDIII_ID());
        propertyInfo2.setType(Long.class);
        propertyInfos.add(propertyInfo2);

        PropertyInfo propertyInfo3 = new PropertyInfo();
        propertyInfo3.setName("Ist_ID");
        propertyInfo3.setValue(box_item.getIst_ID());
        System.out.println("======================================= Ist_ID =  " + box_item.getIst_ID());
        propertyInfo3.setType(Long.class);
        propertyInfos.add(propertyInfo3);

        PropertyInfo propertyInfo4 = new PropertyInfo();
        propertyInfo4.setName("Sub_Ist_ID");
        propertyInfo4.setValue(box_item.getSub_Ist_ID());
        System.out.println("======================================= Sub_Ist_ID =  " + box_item.getSub_Ist_ID());
        propertyInfo4.setType(Long.class);
        propertyInfos.add(propertyInfo4);

        PropertyInfo propertyInfo5 = new PropertyInfo();
        propertyInfo5.setName("Bu_ID");
        propertyInfo5.setValue(UserSingleton.get().getUserInfo().getBu_ID());
        System.out.println("======================================= Bu_ID =  " + UserSingleton.get().getUserInfo().getBu_ID());
        propertyInfo5.setType(Integer.class);
        propertyInfos.add(propertyInfo5);

        PropertyInfo propertyInfo6 = new PropertyInfo();
        propertyInfo6.setName("HR_Name");
        propertyInfo6.setValue(UserSingleton.get().getHRName());
        System.out.println("======================================= HR_Name =  " + UserSingleton.get().getHRName());
        propertyInfo6.setType(String.class);
        propertyInfos.add(propertyInfo6);

        PropertyInfo propertyInfo7 = new PropertyInfo();
        propertyInfo7.setName("Scan_Code");
        propertyInfo7.setValue(scan_code);
        System.out.println("======================================= Scan_Code =  " + scan_code);
        propertyInfo7.setType(String.class);
        propertyInfos.add(propertyInfo7);

        PropertyInfo propertyInfo8 = new PropertyInfo();
        propertyInfo8.setName("Item_ID");
        propertyInfo8.setValue(box_item.getItem_ID());
        System.out.println("======================================= Item_ID =  " + box_item.getItem_ID());
        propertyInfo8.setType(Integer.class);
        propertyInfos.add(propertyInfo8);

        //todo
//        PropertyInfo propertyInfo5 = new PropertyInfo();
//        propertyInfo4.setName("SQL");
//        propertyInfo4.setValue(sql );
//        propertyInfo4.setType(String.class);
//        propertyInfos.add(propertyInfo5);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;
        WsResult ws_result = Get_WS_Result(obj);
        return ws_result;

    }


    //将物料入相应的库,成品账
    //Bu_ID , InDate As Date, RecordNo , WC_ID ,
    // WC_Name , PS_ID , Product_ID , Item_ID ,
    // IV_ID , InQty As Double, ManuLotNo , ManuDate As Date,
    // Ist_ID , Remark , Recorder , RecorderName
//    public static WsResult op_Product_Manu_In_Not_Pallet(WCSubProductItemEntity box_item,long DIII_ID,long Ist_ID,long Sub_Ist_ID) {
//        String webMethodName = "op_Product_Manu_In_Not_Pallet";
//        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
//        PropertyInfo propertyInfo = new PropertyInfo();
//        propertyInfo.setName("SenderID");
////        propertyInfo.setValue(UserInfoEntity.ID);
//        propertyInfo.setValue(UserSingleton.get().getHRID());
//        propertyInfo.setType(Integer.class);
//        propertyInfos.add(propertyInfo);
//
//        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
//        SoapObject obj = (SoapObject) envelope.bodyIn;
//        WsResult ws_result = Get_WS_Result(obj);
//        return ws_result;
//
//    }

    //Bu_ID , InDate As Date, RecordNo , WC_ID ,
    // WC_Name , PS_ID , Product_ID , Item_ID ,
    // IV_ID , InQty As Double, ManuLotNo , ManuDate As Date,
    // Ist_ID , Remark , Recorder , RecorderName
//    public static WsResult op_Product_Manu_In_Not_Pallet(WcIdNameEntity wcIdNameEntity, WCSubProductItemEntity subProductItemEntity, Date InDate, String RecordNo,
//                                                         Date ManuDate, String Remark, int Recorder, String RecorderName,
//                                                         long Ist_ID, long Sub_Ist_ID, int qty) {

//    Public Function op_Product_Manu_In_Not_Pallet(BoxID As Long, Bu_ID As Integer, RecordNo As String, PS_ID As Long, Product_ID As Long,
//    Item_ID As Long, IV_ID As Long, InQty As Double, ManuLotNo As String, ManuDate As Date, Ist_ID As Long,
//    Remark As String, Recorder As Integer, RecorderName As String) As Tuple(Of Boolean, String)

    public static WsResult op_Product_Manu_In_Not_Pallet(int BoxID, WCSubProductItemEntity subProductItemEntity, String RecordNo,
                                                         Date ManuDate, String Remark, int Recorder, String RecorderName,
                                                         long Ist_ID, long Sub_Ist_ID, int qty) {

        String webMethodName = "op_Product_Manu_In_Not_Pallet";
//        String webMethodName = "op_Product_Manu_In_Not_Pallet_1";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();


        //=====================================================================  注意 变量的顺序也很重要
        //// TODO: 2019/12/31 indate
//        PropertyInfo propertyInfo2 = new PropertyInfo();
//        propertyInfo2.setName("InDate");
//        propertyInfo2.setValue(InDate);
//        propertyInfo2.setType(Date.class);
//        propertyInfos.add(propertyInfo2);
//        System.out.println("================================InDate = " + InDate.toString());

        PropertyInfo propertyInfo1 = new PropertyInfo();
        propertyInfo1.setName("BoxID");
        propertyInfo1.setValue(BoxID);
//        propertyInfo1.setType(Long.class);
        propertyInfo1.setType(Integer.class);
        propertyInfos.add(propertyInfo1);
        System.out.println("================================BoxID = " + BoxID);

        PropertyInfo propertyInfo2 = new PropertyInfo();
        propertyInfo2.setName("Bu_ID");
        propertyInfo2.setValue(UserSingleton.get().getUserInfo().getBu_ID());
        propertyInfo2.setType(Integer.class);
        propertyInfos.add(propertyInfo2);
        System.out.println("================================Bu_ID = " + UserSingleton.get().getUserInfo().getBu_ID());

        PropertyInfo propertyInfo3 = new PropertyInfo();
        propertyInfo3.setName("RecordNo");
        propertyInfo3.setValue(RecordNo);
        propertyInfo3.setType(String.class);
        propertyInfos.add(propertyInfo3);

        System.out.println("================================RecordNo = " + RecordNo);

        //// TODO: 2019/12/31 wc_id  ?
//        PropertyInfo propertyInfo4 = new PropertyInfo();
//        propertyInfo4.setName("WC_ID");
//        propertyInfo4.setValue(wcIdNameEntity.getWcId());
//        propertyInfo4.setType(Long.class);
//        propertyInfos.add(propertyInfo4);
//        System.out.println("================================WC_ID = " + wcIdNameEntity.getWcId());
//
//        PropertyInfo propertyInfo5 = new PropertyInfo();
//        propertyInfo5.setName("WC_Name");
//        propertyInfo5.setValue(wcIdNameEntity.getWcName());
//        propertyInfo5.setType(String.class);
//        propertyInfos.add(propertyInfo5);
//        System.out.println("================================WC_Name = " + wcIdNameEntity.getWcName());

        PropertyInfo propertyInfo6 = new PropertyInfo();
        propertyInfo6.setName("PS_ID");
        propertyInfo6.setValue(subProductItemEntity.getWcSubProductEntity().getPsId());
        propertyInfo6.setType(Long.class);
        propertyInfos.add(propertyInfo6);
        System.out.println("================================PS_ID = " + subProductItemEntity.getWcSubProductEntity().getPsId());
//
        PropertyInfo propertyInfo7 = new PropertyInfo();
        propertyInfo7.setName("Product_ID");
        propertyInfo7.setValue(subProductItemEntity.getWcSubProductEntity().getProductId());
        propertyInfo7.setType(Long.class);
        propertyInfos.add(propertyInfo7);
        System.out.println("================================Product_ID = " + subProductItemEntity.getWcSubProductEntity().getProductId());
//
        PropertyInfo propertyInfo8 = new PropertyInfo();
        propertyInfo8.setName("Item_ID");
        propertyInfo8.setValue(subProductItemEntity.getWcSubProductEntity().getItemId());
        propertyInfo8.setType(Long.class);
        propertyInfos.add(propertyInfo8);
        System.out.println("================================Item_ID = " + subProductItemEntity.getWcSubProductEntity().getItemId());
//
        PropertyInfo propertyInfo9 = new PropertyInfo();
        propertyInfo9.setName("IV_ID");
        propertyInfo9.setValue(subProductItemEntity.getWcSubProductEntity().getIvId());
        propertyInfo9.setType(Long.class);
        propertyInfos.add(propertyInfo9);
        System.out.println("================================IV_ID = " + subProductItemEntity.getWcSubProductEntity().getIvId());
//
        PropertyInfo propertyInfo10 = new PropertyInfo();
        propertyInfo10.setName("InQty");
//        propertyInfo10.setValue(subProductItemEntity.getQty());
//        propertyInfo10.setValue(Double.valueOf(subProductItemEntity.getQty()));
//        propertyInfo10.setValue(subProductItemEntity.getQty());
//        propertyInfo10.setType(Double.class);
//        propertyInfo10.setType(Float.class);
        propertyInfo10.setValue(qty);
        propertyInfo10.setType(Integer.class);
        propertyInfos.add(propertyInfo10);
        System.out.println("================================InQty = " + subProductItemEntity.getQty());
        System.out.println("================================InQty = " + Double.valueOf(subProductItemEntity.getQty()));

//        ManuLotNo , ManuDate As Date,
        // Ist_ID , Remark , Recorder , RecorderName
        PropertyInfo propertyInfo11 = new PropertyInfo();
        propertyInfo11.setName("ManuLotNo");
        propertyInfo11.setValue(subProductItemEntity.getLotNo());
        propertyInfo11.setType(String.class);
        propertyInfos.add(propertyInfo11);
        System.out.println("================================ManuLotNo = " + subProductItemEntity.getLotNo());

//        //// TODO: 2019/12/31 manuDate
        PropertyInfo propertyInfo12 = new PropertyInfo();
        propertyInfo12.setName("ManuDate");
        propertyInfo12.setValue(ManuDate);
        propertyInfo12.setType(Date.class);
        propertyInfos.add(propertyInfo12);
        System.out.println("================================ManuDate = " + ManuDate);

        PropertyInfo propertyInfo13 = new PropertyInfo();
        propertyInfo13.setName("Ist_ID");
        propertyInfo13.setValue(Ist_ID);
        propertyInfo13.setType(Long.class);
        propertyInfos.add(propertyInfo13);
        System.out.println("================================Ist_ID = " + Ist_ID);

        PropertyInfo propertyInfo14 = new PropertyInfo();
        propertyInfo14.setName("Remark");
        propertyInfo14.setValue(Remark);
        propertyInfo14.setType(String.class);
        propertyInfos.add(propertyInfo14);
        System.out.println("================================Remark = " + Remark);

        PropertyInfo propertyInfo15 = new PropertyInfo();
        propertyInfo15.setName("Recorder");
        propertyInfo15.setValue(Recorder);
        propertyInfo15.setType(Integer.class);
        propertyInfos.add(propertyInfo15);
        System.out.println("================================Recorder = " + Recorder);

        PropertyInfo propertyInfo16 = new PropertyInfo();
        propertyInfo16.setName("RecorderName");
        propertyInfo16.setValue(RecorderName);
        propertyInfo16.setType(String.class);
        propertyInfos.add(propertyInfo16);
        System.out.println("================================RecorderName = " + RecorderName);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        if (envelope != null) {
            if (envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
                result.setResult(false);
                return result;
            } else {
                SoapObject obj = (SoapObject) envelope.bodyIn;
                WsResult ws_result = Get_WS_Result(obj);
                return ws_result;
            }
        }
        return null;

    }


    //成品扫描托盘入库  BoxID As Long, Ist_ID As Long, Remark As String, Recorder As Integer
    public static WsResult op_Product_Manu_In_Pallet(int BoxID,
                                                     long Ist_ID, long Sub_Ist_ID, String Remark) {

//        String webMethodName = "op_Product_Manu_In_Pallet";
        //// TODO: 2024/7/10 重大改动，成品入库防重复 ,并新增两个字段，传入的uuid RequestID As String, LanguageID As Integer
        String webMethodName = "op_Product_Manu_In_Pallet_Request";
//        String webMethodName = "op_Product_Manu_In_Not_Pallet_1";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        UUID uuid = UUID.randomUUID();
        String uuidStr = uuid.toString();

        int LanguageID = 0;

        AddPropertyInfo(propertyInfos, "RequestID", uuidStr);
        AddPropertyInfo(propertyInfos, "LanguageID", LanguageID);
        AddPropertyInfo(propertyInfos, "BoxID", BoxID);
        AddPropertyInfo(propertyInfos, "Ist_ID", Ist_ID);
        AddPropertyInfo(propertyInfos, "Sub_Ist_ID", Sub_Ist_ID);
        AddPropertyInfo(propertyInfos, "Remark", Remark);
        AddPropertyInfo(propertyInfos, "Recorder", UserSingleton.get().getUserInfo().getHR_ID());

//        PropertyInfo propertyInfo1 = new PropertyInfo();
//        propertyInfo1.setName("BoxID");
//        propertyInfo1.setValue(BoxID);
////        propertyInfo1.setType(Long.class);
//        propertyInfo1.setType(Integer.class);
//        propertyInfos.add(propertyInfo1);
//        System.out.println("================================BoxID = " + BoxID);
//
//
//        PropertyInfo propertyInfo2 = new PropertyInfo();
//        propertyInfo2.setName("Ist_ID");
//        propertyInfo2.setValue(Ist_ID);
//        propertyInfo2.setType(Long.class);
//        propertyInfos.add(propertyInfo2);
//        System.out.println("================================Ist_ID = " + Ist_ID);
//
//        PropertyInfo propertyInfo3 = new PropertyInfo();
//        propertyInfo3.setName("Sub_Ist_ID");
//        propertyInfo3.setValue(Sub_Ist_ID);
//        propertyInfo3.setType(Long.class);
//        propertyInfos.add(propertyInfo3);
//        System.out.println("================================Sub_Ist_ID = " + Sub_Ist_ID);
//
//
//        PropertyInfo propertyInfo4 = new PropertyInfo();
//        propertyInfo4.setName("Remark");
//        propertyInfo4.setValue(Remark);
//        propertyInfo4.setType(String.class);
//        propertyInfos.add(propertyInfo4);
//        System.out.println("================================Remark = " + Remark);
//
//        PropertyInfo propertyInfo5 = new PropertyInfo();
//        propertyInfo5.setName("Recorder");
//        propertyInfo5.setValue(UserSingleton.get().getUserInfo().getHR_ID());
//        propertyInfo5.setType(Integer.class);
//        propertyInfos.add(propertyInfo5);
//        System.out.println("================================Recorder = " + UserSingleton.get().getUserInfo().getHR_ID());


        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        if (envelope != null) {
            if (envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
                result.setResult(false);
                return result;
            } else {
                SoapObject obj = (SoapObject) envelope.bodyIn;
                WsResult ws_result = Get_WS_Result(obj);
                return ws_result;
            }
        }
        return null;

    }

    //成品车间仓尾数扫描托盘出库
    public static WsResult op_Product_Manu_Out_Bu_Warehouse_Account(int BoxID,
                                                                    long Entity_ID, String Entity_Name, String RecordNo, int Qty) {

//        op_Product_Manu_Out_From_Bu_Warehouse_To_Wukong(BoxID As Long, Entity_ID As Long,
//                Entity_Name As String, RecordNo As String, HR_ID As Integer, Qty As Decimal)

        String webMethodName = "op_Product_Manu_Out_From_Bu_Warehouse_To_Wukong";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        PropertyInfo propertyInfo1 = new PropertyInfo();
        propertyInfo1.setName("BoxID");
        propertyInfo1.setValue(BoxID);
//        propertyInfo1.setType(Long.class);
        propertyInfo1.setType(Integer.class);
        propertyInfos.add(propertyInfo1);
        System.out.println("================================BoxID = " + BoxID);


        PropertyInfo propertyInfo2 = new PropertyInfo();
        propertyInfo2.setName("Entity_ID");
        propertyInfo2.setValue(Entity_ID);
        propertyInfo2.setType(Long.class);
        propertyInfos.add(propertyInfo2);
        System.out.println("================================Entity_ID = " + Entity_ID);

        PropertyInfo propertyInfo3 = new PropertyInfo();
        propertyInfo3.setName("Entity_Name");
        propertyInfo3.setValue(Entity_Name);
        propertyInfo3.setType(String.class);
        propertyInfos.add(propertyInfo3);
        System.out.println("================================Entity_Name = " + Entity_Name);


        PropertyInfo propertyInfo4 = new PropertyInfo();
        propertyInfo4.setName("RecordNo");
        propertyInfo4.setValue(RecordNo);
        propertyInfo4.setType(String.class);
        propertyInfos.add(propertyInfo4);
        System.out.println("================================RecordNo = " + RecordNo);

        PropertyInfo propertyInfo5 = new PropertyInfo();
        propertyInfo5.setName("HR_ID");
        propertyInfo5.setValue(UserSingleton.get().getUserInfo().getHR_ID());
        propertyInfo5.setType(Integer.class);
        propertyInfos.add(propertyInfo5);
        System.out.println("================================HR_ID = " + UserSingleton.get().getUserInfo().getHR_ID());


        PropertyInfo propertyInfo6 = new PropertyInfo();
        propertyInfo6.setName("Qty");
        propertyInfo6.setValue(Qty);
//        propertyInfo1.setType(Long.class);
        propertyInfo6.setType(Integer.class);
        propertyInfos.add(propertyInfo6);
        System.out.println("================================Qty = " + Qty);


        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        if (envelope != null) {
            if (envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
                result.setResult(false);
                return result;
            } else {
                SoapObject obj = (SoapObject) envelope.bodyIn;
                WsResult ws_result = Get_WS_Result(obj);
                return ws_result;
            }
        }
        return null;

    }

    //成品车间仓尾数扫描托盘入库  BoxID As Long, Ist_ID As Long, Remark As String, Recorder As Integer
    public static WsResult op_Product_Manu_In_Bu_Warehouse_Account(int BoxID,
                                                                   long Ist_ID, long Sub_Ist_ID, String Remark) {

        String webMethodName = "op_Product_Manu_In_Bu_Warehouse_Account";
//        String webMethodName = "op_Product_Manu_In_Not_Pallet_1";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        PropertyInfo propertyInfo1 = new PropertyInfo();
        propertyInfo1.setName("BoxID");
        propertyInfo1.setValue(BoxID);
//        propertyInfo1.setType(Long.class);
        propertyInfo1.setType(Integer.class);
        propertyInfos.add(propertyInfo1);
        System.out.println("================================BoxID = " + BoxID);


        PropertyInfo propertyInfo2 = new PropertyInfo();
        propertyInfo2.setName("Ist_ID");
        propertyInfo2.setValue(Ist_ID);
        propertyInfo2.setType(Long.class);
        propertyInfos.add(propertyInfo2);
        System.out.println("================================Ist_ID = " + Ist_ID);

        PropertyInfo propertyInfo3 = new PropertyInfo();
        propertyInfo3.setName("Sub_Ist_ID");
        propertyInfo3.setValue(Sub_Ist_ID);
        propertyInfo3.setType(Long.class);
        propertyInfos.add(propertyInfo3);
        System.out.println("================================Sub_Ist_ID = " + Sub_Ist_ID);


        PropertyInfo propertyInfo4 = new PropertyInfo();
        propertyInfo4.setName("Remark");
        propertyInfo4.setValue(Remark);
        propertyInfo4.setType(String.class);
        propertyInfos.add(propertyInfo4);
        System.out.println("================================Remark = " + Remark);

        PropertyInfo propertyInfo5 = new PropertyInfo();
        propertyInfo5.setName("Recorder");
        propertyInfo5.setValue(UserSingleton.get().getUserInfo().getHR_ID());
        propertyInfo5.setType(Integer.class);
        propertyInfos.add(propertyInfo5);
        System.out.println("================================Recorder = " + UserSingleton.get().getUserInfo().getHR_ID());


        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        if (envelope != null) {
            if (envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
                result.setResult(false);
                return result;
            } else {
                SoapObject obj = (SoapObject) envelope.bodyIn;
                WsResult ws_result = Get_WS_Result(obj);
                return ws_result;
            }
        }
        return null;

    }

    //成品车间仓尾数扫描托盘入库  Function op_Scan_Product_To_Fractional_Library(SenderID As Long, Box_ID As Long, Remark As String, Bu_ID As Integer, Ist_ID As Long, Sub_Ist_ID As Long)
    public static WsResult op_Scan_Product_To_Fractional_Library(int BoxID,
                                                                   long Ist_ID, long Sub_Ist_ID, String Remark) {

        String webMethodName = "op_Scan_Product_To_Fractional_Library";
//        String webMethodName = "op_Product_Manu_In_Not_Pallet_1";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        PropertyInfo propertyInfo0 = new PropertyInfo();
        propertyInfo0.setName("SenderID");
        propertyInfo0.setValue(UserSingleton.get().getHRID());
//        propertyInfo1.setType(Long.class);
        propertyInfo0.setType(Integer.class);
        propertyInfos.add(propertyInfo0);

        PropertyInfo propertyInfo1 = new PropertyInfo();
        propertyInfo1.setName("Box_ID");
        propertyInfo1.setValue(BoxID);
//        propertyInfo1.setType(Long.class);
        propertyInfo1.setType(Integer.class);
        propertyInfos.add(propertyInfo1);
        System.out.println("================================BoxID = " + BoxID);

        PropertyInfo propertyInfo4 = new PropertyInfo();
        propertyInfo4.setName("Remark");
        propertyInfo4.setValue(Remark);
        propertyInfo4.setType(String.class);
        propertyInfos.add(propertyInfo4);
        System.out.println("================================Remark = " + Remark);

        PropertyInfo propertyInfo5 = new PropertyInfo();
        propertyInfo5.setName("Bu_ID");
        propertyInfo5.setValue(UserSingleton.get().getUserInfo().getBu_ID());
        propertyInfo5.setType(Integer.class);
        propertyInfos.add(propertyInfo5);


        PropertyInfo propertyInfo2 = new PropertyInfo();
        propertyInfo2.setName("Ist_ID");
        propertyInfo2.setValue(Ist_ID);
        propertyInfo2.setType(Long.class);
        propertyInfos.add(propertyInfo2);
        System.out.println("================================Ist_ID = " + Ist_ID);

        PropertyInfo propertyInfo3 = new PropertyInfo();
        propertyInfo3.setName("Sub_Ist_ID");
        propertyInfo3.setValue(Sub_Ist_ID);
        propertyInfo3.setType(Long.class);
        propertyInfos.add(propertyInfo3);
        System.out.println("================================Sub_Ist_ID = " + Sub_Ist_ID);







        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        if (envelope != null) {
            if (envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
                result.setResult(false);
                return result;
            } else {
                SoapObject obj = (SoapObject) envelope.bodyIn;
                WsResult ws_result = Get_WS_Result(obj);
                return ws_result;
            }
        }
        return null;

    }

    //成品车间仓尾数扫描托盘释放尾数  Function op_Scan_Product_To_Release_Fractional_Library(SenderID As integer,
    // Box_ID As integer, Remark As String, Bu_ID As Integer)
    public static WsResult op_Scan_Product_To_Release_Fractional_Library(int BoxID,
                                                                   String Remark) {

        String webMethodName = "op_Scan_Product_To_Release_Fractional_Library";
//        String webMethodName = "op_Product_Manu_In_Not_Pallet_1";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        PropertyInfo propertyInfo0 = new PropertyInfo();
        propertyInfo0.setName("SenderID");
        propertyInfo0.setValue(UserSingleton.get().getHRID());
//        propertyInfo1.setType(Long.class);
        propertyInfo0.setType(Integer.class);
        propertyInfos.add(propertyInfo0);

        PropertyInfo propertyInfo1 = new PropertyInfo();
        propertyInfo1.setName("Box_ID");
        propertyInfo1.setValue(BoxID);
//        propertyInfo1.setType(Long.class);
        propertyInfo1.setType(Integer.class);
        propertyInfos.add(propertyInfo1);
        System.out.println("================================BoxID = " + BoxID);

        PropertyInfo propertyInfo4 = new PropertyInfo();
        propertyInfo4.setName("Remark");
        propertyInfo4.setValue(Remark);
        propertyInfo4.setType(String.class);
        propertyInfos.add(propertyInfo4);
        System.out.println("================================Remark = " + Remark);

        PropertyInfo propertyInfo5 = new PropertyInfo();
        propertyInfo5.setName("Bu_ID");
        propertyInfo5.setValue(UserSingleton.get().getUserInfo().getBu_ID());
        propertyInfo5.setType(Integer.class);
        propertyInfos.add(propertyInfo5);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        if (envelope != null) {
            if (envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
                result.setResult(false);
                return result;
            } else {
                SoapObject obj = (SoapObject) envelope.bodyIn;
                WsResult ws_result = Get_WS_Result(obj);
                return ws_result;
            }
        }
        return null;

    }

    /**
     * 2023-09-16 添加一个webservice中的可选 参数option  DirectIn boolean
     *
     * @param BoxID
     * @param Ist_ID
     * @param Sub_Ist_ID
     * @param Remark
     * @return
     */
    public static WsResult op_Product_Manu_In_Pallet_Neglect_Month(int BoxID,
                                                                   long Ist_ID, long Sub_Ist_ID, String Remark) {
        //// TODO: 2024/7/10 成品入库防错
//        String webMethodName = "op_Product_Manu_In_Pallet";
        String webMethodName = "op_Product_Manu_In_Pallet_Request";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        UUID uuid = UUID.randomUUID();
        String uuidStr = uuid.toString();

        int LanguageID = 0;

        AddPropertyInfo(propertyInfos, "RequestID", uuidStr);
        AddPropertyInfo(propertyInfos, "LanguageID", LanguageID);
        AddPropertyInfo(propertyInfos, "BoxID", BoxID);
        AddPropertyInfo(propertyInfos, "Ist_ID", Ist_ID);
        AddPropertyInfo(propertyInfos, "Sub_Ist_ID", Sub_Ist_ID);
        AddPropertyInfo(propertyInfos, "Remark", Remark);
        AddPropertyInfo(propertyInfos, "Recorder", UserSingleton.get().getUserInfo().getHR_ID());
        AddPropertyInfo(propertyInfos, "DirectIn", true);
        AddPropertyInfo(propertyInfos, "Month", "");

//        PropertyInfo propertyInfo1 = new PropertyInfo();
//        propertyInfo1.setName("BoxID");
//        propertyInfo1.setValue(BoxID);
////        propertyInfo1.setType(Long.class);
//        propertyInfo1.setType(Integer.class);
//        propertyInfos.add(propertyInfo1);
//        System.out.println("================================BoxID = " + BoxID);
//
//
//        PropertyInfo propertyInfo2 = new PropertyInfo();
//        propertyInfo2.setName("Ist_ID");
//        propertyInfo2.setValue(Ist_ID);
//        propertyInfo2.setType(Long.class);
//        propertyInfos.add(propertyInfo2);
//        System.out.println("================================Ist_ID = " + Ist_ID);
//
//        PropertyInfo propertyInfo3 = new PropertyInfo();
//        propertyInfo3.setName("Sub_Ist_ID");
//        propertyInfo3.setValue(Sub_Ist_ID);
//        propertyInfo3.setType(Long.class);
//        propertyInfos.add(propertyInfo3);
//        System.out.println("================================Sub_Ist_ID = " + Sub_Ist_ID);
//
//
//        PropertyInfo propertyInfo4 = new PropertyInfo();
//        propertyInfo4.setName("Remark");
//        propertyInfo4.setValue(Remark);
//        propertyInfo4.setType(String.class);
//        propertyInfos.add(propertyInfo4);
//        System.out.println("================================Remark = " + Remark);
//
//        PropertyInfo propertyInfo5 = new PropertyInfo();
//        propertyInfo5.setName("Recorder");
//        propertyInfo5.setValue(UserSingleton.get().getUserInfo().getHR_ID());
//        propertyInfo5.setType(Integer.class);
//        propertyInfos.add(propertyInfo5);
//        System.out.println("================================Recorder = " + UserSingleton.get().getUserInfo().getHR_ID());
//
//        PropertyInfo propertyInfo6 = new PropertyInfo();
//        propertyInfo6.setName("DirectIn");
//        propertyInfo6.setValue(true);
//        propertyInfo6.setType(Boolean.class);
//        propertyInfos.add(propertyInfo6);
//
//        PropertyInfo propertyInfo7 = new PropertyInfo();
//        propertyInfo7.setName("Month");
//        propertyInfo7.setValue("");
//        propertyInfo7.setType(String.class);
//        propertyInfos.add(propertyInfo7);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        if (envelope != null) {
            if (envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
                result.setResult(false);
                return result;
            } else {
                SoapObject obj = (SoapObject) envelope.bodyIn;
                WsResult ws_result = Get_WS_Result(obj);
                return ws_result;
            }
        }
        return null;

    }

    //    2023-09-16 添加一个webservice中的可选 参数option  month string
    public static WsResult op_Product_Manu_In_Pallet_Modify_Month(int BoxID,
                                                                  long Ist_ID, long Sub_Ist_ID, String Remark, String month) {

        //// TODO: 2024/7/10 成品入库重复
//        String webMethodName = "op_Product_Manu_In_Pallet";
        String webMethodName = "op_Product_Manu_In_Pallet_Request";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        UUID uuid = UUID.randomUUID();
        String uuidStr = uuid.toString();

        int LanguageID = 0;

        AddPropertyInfo(propertyInfos, "RequestID", uuidStr);
        AddPropertyInfo(propertyInfos, "LanguageID", LanguageID);
        AddPropertyInfo(propertyInfos, "BoxID", BoxID);
        AddPropertyInfo(propertyInfos, "Ist_ID", Ist_ID);
        AddPropertyInfo(propertyInfos, "Sub_Ist_ID", Sub_Ist_ID);
        AddPropertyInfo(propertyInfos, "Remark", Remark);
        AddPropertyInfo(propertyInfos, "Recorder", UserSingleton.get().getUserInfo().getHR_ID());
        AddPropertyInfo(propertyInfos, "DirectIn", false);
        AddPropertyInfo(propertyInfos, "Month", month);

//        PropertyInfo propertyInfo1 = new PropertyInfo();
//        propertyInfo1.setName("BoxID");
//        propertyInfo1.setValue(BoxID);
////        propertyInfo1.setType(Long.class);
//        propertyInfo1.setType(Integer.class);
//        propertyInfos.add(propertyInfo1);
//        System.out.println("================================BoxID = " + BoxID);
//
//
//        PropertyInfo propertyInfo2 = new PropertyInfo();
//        propertyInfo2.setName("Ist_ID");
//        propertyInfo2.setValue(Ist_ID);
//        propertyInfo2.setType(Long.class);
//        propertyInfos.add(propertyInfo2);
//        System.out.println("================================Ist_ID = " + Ist_ID);
//
//        PropertyInfo propertyInfo3 = new PropertyInfo();
//        propertyInfo3.setName("Sub_Ist_ID");
//        propertyInfo3.setValue(Sub_Ist_ID);
//        propertyInfo3.setType(Long.class);
//        propertyInfos.add(propertyInfo3);
//        System.out.println("================================Sub_Ist_ID = " + Sub_Ist_ID);
//
//
//        PropertyInfo propertyInfo4 = new PropertyInfo();
//        propertyInfo4.setName("Remark");
//        propertyInfo4.setValue(Remark);
//        propertyInfo4.setType(String.class);
//        propertyInfos.add(propertyInfo4);
//        System.out.println("================================Remark = " + Remark);
//
//        PropertyInfo propertyInfo5 = new PropertyInfo();
//        propertyInfo5.setName("Recorder");
//        propertyInfo5.setValue(UserSingleton.get().getUserInfo().getHR_ID());
//        propertyInfo5.setType(Integer.class);
//        propertyInfos.add(propertyInfo5);
//        System.out.println("================================Recorder = " + UserSingleton.get().getUserInfo().getHR_ID());
//
//        PropertyInfo propertyInfo6 = new PropertyInfo();
//        propertyInfo6.setName("DirectIn");
//        propertyInfo6.setValue(false);
//        propertyInfo6.setType(Boolean.class);
//        propertyInfos.add(propertyInfo6);
//
//        PropertyInfo propertyInfo7 = new PropertyInfo();
//        propertyInfo7.setName("Month");
//        propertyInfo7.setValue(month);
//        propertyInfo7.setType(String.class);
//        propertyInfos.add(propertyInfo7);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        if (envelope != null) {
            if (envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
                result.setResult(false);
                return result;
            } else {
                SoapObject obj = (SoapObject) envelope.bodyIn;
                WsResult ws_result = Get_WS_Result(obj);
                return ws_result;
            }
        }
        return null;

    }


    //成品扫描非托盘入库 ,扫非托盘标签  BoxID As Long, Ist_ID As Long, Remark As String, Recorder As Integer
    public static WsResult op_Product_Manu_In_Not_Pallet_Scan_Code_Box(int BoxID,
                                                                       long Ist_ID, long Sub_Ist_ID, String RecordNo, String Remark) {

        String webMethodName = "op_Product_Manu_In_Not_Pallet_Scan_Code_Box";
//        String webMethodName = "op_Product_Manu_In_Not_Pallet_1";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        PropertyInfo propertyInfo1 = new PropertyInfo();
        propertyInfo1.setName("BoxID");
        propertyInfo1.setValue(BoxID);
//        propertyInfo1.setType(Long.class);
        propertyInfo1.setType(Integer.class);
        propertyInfos.add(propertyInfo1);
        System.out.println("================================BoxID = " + BoxID);


        PropertyInfo propertyInfo2 = new PropertyInfo();
        propertyInfo2.setName("Ist_ID");
        propertyInfo2.setValue(Ist_ID);
        propertyInfo2.setType(Long.class);
        propertyInfos.add(propertyInfo2);
        System.out.println("================================Ist_ID = " + Ist_ID);

        PropertyInfo propertyInfo3 = new PropertyInfo();
        propertyInfo3.setName("Sub_Ist_ID");
        propertyInfo3.setValue(Sub_Ist_ID);
        propertyInfo3.setType(Long.class);
        propertyInfos.add(propertyInfo3);
        System.out.println("================================Sub_Ist_ID = " + Sub_Ist_ID);

        PropertyInfo propertyInfo4 = new PropertyInfo();
        propertyInfo4.setName("RecordNo");
        propertyInfo4.setValue(RecordNo);
        propertyInfo4.setType(String.class);
        propertyInfos.add(propertyInfo4);
        System.out.println("================================Remark = " + Remark);


        PropertyInfo propertyInfo5 = new PropertyInfo();
        propertyInfo5.setName("Remark");
        propertyInfo5.setValue(Remark);
        propertyInfo5.setType(String.class);
        propertyInfos.add(propertyInfo5);
        System.out.println("================================Remark = " + Remark);

        PropertyInfo propertyInfo6 = new PropertyInfo();
        propertyInfo6.setName("Recorder");
        propertyInfo6.setValue(UserSingleton.get().getUserInfo().getHR_ID());
        propertyInfo6.setType(Integer.class);
        propertyInfos.add(propertyInfo6);
        System.out.println("================================Recorder = " + UserSingleton.get().getUserInfo().getHR_ID());


        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        if (envelope != null) {
            if (envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
                result.setResult(false);
                return result;
            } else {
                SoapObject obj = (SoapObject) envelope.bodyIn;
                WsResult ws_result = Get_WS_Result(obj);
                return ws_result;
            }
        }
        return null;

    }


    /*

     */


//    Function op_Pro_Pallet_Sale_Out_Mobile(DP_Order_ID As Long, Delivery_ID As Long, BoxIDList As List(Of Long), HR_ID As Integer, Bu_ID As Integer, SheetNo As String, CF_Name As String) As Tuple(Of Boolean, String)

    public static WsResult op_Pro_Pallet_Sale_Out_Mobile(long DO_ID, long Delivery_ID, ArrayList<Integer> BoxIDList,
                                                         String SheetNo, String CFName) {
        String webMethodName = "op_Pro_Pallet_Sale_Out_Mobile";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        PropertyInfo propertyInfo1 = new PropertyInfo();
        propertyInfo1.setName("DP_Order_ID");
        propertyInfo1.setValue(DO_ID);
        propertyInfo1.setType(Long.class);
        propertyInfos.add(propertyInfo1);
        System.out.println("================================DO_ID = " + DO_ID);

        PropertyInfo propertyInfo2 = new PropertyInfo();
        propertyInfo2.setName("Delivery_ID");
        propertyInfo2.setValue(Delivery_ID);
        propertyInfo2.setType(Long.class);
        propertyInfos.add(propertyInfo2);
        System.out.println("================================Delivery_ID = " + Delivery_ID);

        PropertyInfo propertyInfo3 = new PropertyInfo();
        propertyInfo3.setName("BoxIDList");
        propertyInfo3.setValue(BoxIDList);
        propertyInfo3.setType(Date.class);
        propertyInfos.add(propertyInfo3);
        System.out.println("================================BoxIDList = " + BoxIDList);


        PropertyInfo propertyInfo4 = new PropertyInfo();
        propertyInfo4.setName("HR_ID");
        propertyInfo4.setValue(UserSingleton.get().getHRID());
        propertyInfo4.setType(Integer.class);
        propertyInfos.add(propertyInfo4);
        System.out.println("================================HR_ID = " + UserSingleton.get().getHRID());

        PropertyInfo propertyInfo5 = new PropertyInfo();
        propertyInfo5.setName("Bu_ID");
        //// TODO: 2020/3/27 车间与操作员关系？
        propertyInfo5.setValue(UserSingleton.get().getUserInfo().getBu_ID());
        propertyInfo5.setType(Integer.class);
        propertyInfos.add(propertyInfo5);
        System.out.println("================================Bu_ID = " + UserSingleton.get().getUserInfo().getBu_ID());

        PropertyInfo propertyInfo6 = new PropertyInfo();
        propertyInfo6.setName("SheetNo");
        propertyInfo6.setValue(SheetNo);
        propertyInfo6.setType(String.class);
        propertyInfos.add(propertyInfo6);
        System.out.println("================================SheetNo = " + SheetNo);


        PropertyInfo propertyInfo7 = new PropertyInfo();
        propertyInfo7.setName("CFName");
        propertyInfo7.setValue(CFName);
        propertyInfo7.setType(String.class);
        propertyInfos.add(propertyInfo7);
        System.out.println("================================CFName = " + CFName);


//       long PS_ID , String Qty

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        if (envelope != null) {
            if (envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
                result.setResult(false);
                return result;
            } else {
                SoapObject obj = (SoapObject) envelope.bodyIn;
                WsResult ws_result = Get_WS_Result(obj);
                return ws_result;
            }
        }
        return null;
    }


    public static WsResult op_Product_Manu_Out_Not_Pallet(Date Delivery_Date, long CF_ID,
                                                          String CFName, String SheetNo,
                                                          long Delivery_ID, long DPI_ID, long DO_ID, int PS_ID, String Qty) {
        String webMethodName = "op_Product_Manu_Out_Not_Pallet";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        PropertyInfo propertyInfo1 = new PropertyInfo();
        propertyInfo1.setName("Bu_ID");
        //// TODO: 2020/3/27 车间与操作员关系？
        propertyInfo1.setValue(UserSingleton.get().getUserInfo().getBu_ID());
        propertyInfo1.setType(Integer.class);
        propertyInfos.add(propertyInfo1);
        System.out.println("================================Bu_ID = " + UserSingleton.get().getUserInfo().getBu_ID());

        PropertyInfo propertyInfo2 = new PropertyInfo();
        propertyInfo2.setName("Delivery_Date");
        propertyInfo2.setValue(Delivery_Date);
        propertyInfo2.setType(Date.class);
        propertyInfos.add(propertyInfo2);
        System.out.println("================================Delivery_Date = " + Delivery_Date);

        PropertyInfo propertyInfo3 = new PropertyInfo();
        propertyInfo3.setName("CF_ID");
        propertyInfo3.setValue(CF_ID);
        propertyInfo3.setType(Long.class);
        propertyInfos.add(propertyInfo3);
        System.out.println("================================CF_ID = " + CF_ID);

        PropertyInfo propertyInfo4 = new PropertyInfo();
        propertyInfo4.setName("CFName");
        propertyInfo4.setValue(CFName);
        propertyInfo4.setType(String.class);
        propertyInfos.add(propertyInfo4);
        System.out.println("================================CFName = " + CFName);

        PropertyInfo propertyInfo5 = new PropertyInfo();
        propertyInfo5.setName("SheetNo");
        propertyInfo5.setValue(SheetNo);
        propertyInfo5.setType(String.class);
        propertyInfos.add(propertyInfo5);
        System.out.println("================================SheetNo = " + SheetNo);

        PropertyInfo propertyInfo6 = new PropertyInfo();
        propertyInfo6.setName("HR_ID");
        propertyInfo6.setValue(UserSingleton.get().getHRID());
        propertyInfo6.setType(Integer.class);
        propertyInfos.add(propertyInfo6);
        System.out.println("================================HR_ID = " + UserSingleton.get().getHRID());

        PropertyInfo propertyInfo7 = new PropertyInfo();
        propertyInfo7.setName("Delivery_ID");
        propertyInfo7.setValue(Delivery_ID);
        propertyInfo7.setType(Long.class);
        propertyInfos.add(propertyInfo7);
        System.out.println("================================Delivery_ID = " + Delivery_ID);

        PropertyInfo propertyInfo8 = new PropertyInfo();
        propertyInfo8.setName("DPI_ID");
        propertyInfo8.setValue(DPI_ID);
        propertyInfo8.setType(Long.class);
        propertyInfos.add(propertyInfo8);
        System.out.println("================================DPI_ID = " + DPI_ID);

        PropertyInfo propertyInfo9 = new PropertyInfo();
        propertyInfo9.setName("DO_ID");
        propertyInfo9.setValue(DO_ID);
        propertyInfo9.setType(Long.class);
        propertyInfos.add(propertyInfo9);
        System.out.println("================================DO_ID = " + DO_ID);

//       PropertyInfo propertyInfo9 = new PropertyInfo();
//       propertyInfo9.setName("HR_ID");
//       propertyInfo9.setValue(UserSingleton.get().getHRID());
//       propertyInfo9.setType(Integer.class);
//       propertyInfos.add(propertyInfo9);
//       System.out.println("================================HR_ID = " + UserSingleton.get().getHRID());

        PropertyInfo propertyInfo10 = new PropertyInfo();
        propertyInfo10.setName("PS_ID");
        propertyInfo10.setValue(PS_ID);
        propertyInfo10.setType(Integer.class);
        propertyInfos.add(propertyInfo10);
        System.out.println("================================PS_ID = " + PS_ID);

        PropertyInfo propertyInfo11 = new PropertyInfo();
        propertyInfo11.setName("Qty");
        propertyInfo11.setValue(Qty);
        propertyInfo11.setType(String.class);
        propertyInfos.add(propertyInfo11);
        System.out.println("================================Qty = " + Qty);

//       long PS_ID , String Qty

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        if (envelope != null) {
            if (envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
                result.setResult(false);
                return result;
            } else {
                SoapObject obj = (SoapObject) envelope.bodyIn;
                WsResult ws_result = Get_WS_Result(obj);
                return ws_result;
            }
        }
        return null;
    }

    //成品出库 物流信息
    public static WsResult op_Product_Logistics(int Abroad, int Mass, int Company_ID, int Bu_ID, int DT_ID,
                                                String TrackNo, String DriverName, String DriverTel,
                                                String CarPlateNO, String LogisticsRemark, int Replenish,
                                                String Delivery_No,
                                                int LC_ID, Date Shiping_Date, long SID, String Contract_No, int CF_ID,
                                                Date Arrive_Date, Date LoadTime, String Des_Address) {

        String webMethodName = "saveLogisticsInfoParams";
//        String webMethodName = "op_Product_Manu_In_Not_Pallet_1";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        PropertyInfo propertyInfo1 = new PropertyInfo();
        propertyInfo1.setName("Abroad");
        propertyInfo1.setValue(Abroad);
        propertyInfo1.setType(Integer.class);
        propertyInfos.add(propertyInfo1);

        //// TODO: 2019/12/31 indate
        PropertyInfo propertyInfo2 = new PropertyInfo();
        propertyInfo2.setName("Mass");
        propertyInfo2.setValue(Mass);
        propertyInfo2.setType(Integer.class);
        propertyInfos.add(propertyInfo2);

        PropertyInfo propertyInfo3 = new PropertyInfo();
        propertyInfo3.setName("Company_ID");
        propertyInfo3.setValue(Company_ID);
        propertyInfo3.setType(Integer.class);
        propertyInfos.add(propertyInfo3);


        //// TODO: 2019/12/31 wc_id  ?
        PropertyInfo propertyInfo4 = new PropertyInfo();
        propertyInfo4.setName("Bu_ID");
        propertyInfo4.setValue(Bu_ID);
        propertyInfo4.setType(Integer.class);
        propertyInfos.add(propertyInfo4);

        PropertyInfo propertyInfo5 = new PropertyInfo();
        propertyInfo5.setName("DT_ID");
        propertyInfo5.setValue(DT_ID);
        propertyInfo5.setType(Integer.class);
        propertyInfos.add(propertyInfo5);

        PropertyInfo propertyInfo6 = new PropertyInfo();
        propertyInfo6.setName("TrackNo");
        propertyInfo6.setValue(TrackNo);
        propertyInfo6.setType(String.class);
        propertyInfos.add(propertyInfo6);

        PropertyInfo propertyInfo7 = new PropertyInfo();
        propertyInfo7.setName("DriverName");
        propertyInfo7.setValue(DriverName);
        propertyInfo7.setType(String.class);
        propertyInfos.add(propertyInfo7);

//        String DriverTel ,
//
//        String CarPlateNO ,String LogisticsRemark , int Replenish ,
//
//        String Delivery_No ,
//
//        int  LC_ID , Date Shiping_Date
        PropertyInfo propertyInfo8 = new PropertyInfo();
        propertyInfo8.setName("DriverTel");
        propertyInfo8.setValue(DriverTel);
        propertyInfo8.setType(String.class);
        propertyInfos.add(propertyInfo8);

        PropertyInfo propertyInfo9 = new PropertyInfo();
        propertyInfo9.setName("CarPlateNO");
        propertyInfo9.setValue(CarPlateNO);
        propertyInfo9.setType(String.class);
        propertyInfos.add(propertyInfo9);
//
        PropertyInfo propertyInfo10 = new PropertyInfo();
        propertyInfo10.setName("LogisticsRemark");
//        propertyInfo10.setValue(subProductItemEntity.getQty());
//        propertyInfo10.setValue(Double.valueOf(subProductItemEntity.getQty()));
//        propertyInfo10.setValue(subProductItemEntity.getQty());
//        propertyInfo10.setType(Double.class);
//        propertyInfo10.setType(Float.class);
        propertyInfo10.setValue(LogisticsRemark);
        propertyInfo10.setType(String.class);
        propertyInfos.add(propertyInfo10);

//        ManuLotNo , ManuDate As Date,
        // Ist_ID , Remark , Recorder , RecorderName
        PropertyInfo propertyInfo11 = new PropertyInfo();
        propertyInfo11.setName("Replenish");
        propertyInfo11.setValue(Replenish);
        propertyInfo11.setType(Integer.class);
        propertyInfos.add(propertyInfo11);

//        //// TODO: 2019/12/31 manuDate
        PropertyInfo propertyInfo12 = new PropertyInfo();
        propertyInfo12.setName("Delivery_No");
        propertyInfo12.setValue(Delivery_No);
        propertyInfo12.setType(String.class);
        propertyInfos.add(propertyInfo12);

        PropertyInfo propertyInfo13 = new PropertyInfo();
        propertyInfo13.setName("LC_ID");
        propertyInfo13.setValue(LC_ID);
        propertyInfo13.setType(Integer.class);
        propertyInfos.add(propertyInfo13);

        PropertyInfo propertyInfo14 = new PropertyInfo();
        propertyInfo14.setName("Shiping_Date");
        propertyInfo14.setValue(Shiping_Date);
        propertyInfo14.setType(Date.class);
        propertyInfos.add(propertyInfo14);


//        long SID , String Contract_No , int CF_ID

        PropertyInfo propertyInfo15 = new PropertyInfo();
        propertyInfo15.setName("SID");
        propertyInfo15.setValue(SID);
        propertyInfo15.setType(Long.class);
        propertyInfos.add(propertyInfo15);


        PropertyInfo propertyInfo16 = new PropertyInfo();
        propertyInfo16.setName("Contract_No");
        propertyInfo16.setValue(Contract_No);
        propertyInfo16.setType(String.class);
        propertyInfos.add(propertyInfo16);


        PropertyInfo propertyInfo17 = new PropertyInfo();
        propertyInfo17.setName("CF_ID");
        propertyInfo17.setValue(CF_ID);
        propertyInfo17.setType(Integer.class);
        propertyInfos.add(propertyInfo17);

//        Date Arrive_Date , Date LoadTime?

        PropertyInfo propertyInfo18 = new PropertyInfo();
        propertyInfo18.setName("LoadTime");
        propertyInfo18.setValue(LoadTime);
        propertyInfo18.setType(Date.class);
        propertyInfos.add(propertyInfo18);

        PropertyInfo propertyInfo19 = new PropertyInfo();
        propertyInfo19.setName("Arrive_Date");
        propertyInfo19.setValue(Arrive_Date);
        propertyInfo19.setType(Date.class);
        propertyInfos.add(propertyInfo19);

        PropertyInfo propertyInfo20 = new PropertyInfo();
        propertyInfo20.setName("Des_Address");
        propertyInfo20.setValue(Des_Address);
        propertyInfo20.setType(String.class);
        propertyInfos.add(propertyInfo20);


        PropertyInfo propertyInfo21 = new PropertyInfo();
        propertyInfo21.setName("HR_ID");
        propertyInfo21.setValue(UserSingleton.get().getHRID());
        propertyInfo21.setType(Integer.class);
        propertyInfos.add(propertyInfo21);


        PropertyInfo propertyInfo22 = new PropertyInfo();
        propertyInfo22.setName("HR_Name");
        propertyInfo22.setValue(UserSingleton.get().getHRName());
        propertyInfo22.setType(String.class);
        propertyInfos.add(propertyInfo22);


//        HR_ID

//        PropertyInfo propertyInfo15 = new PropertyInfo();
//        propertyInfo15.setName("Recorder");
//        propertyInfo15.setValue(Recorder);
//        propertyInfo15.setType(Integer.class);
//        propertyInfos.add(propertyInfo15);
//        System.out.println("================================Recorder = " + Recorder);
//
//        PropertyInfo propertyInfo16 = new PropertyInfo();
//        propertyInfo16.setName("RecorderName");
//        propertyInfo16.setValue(RecorderName);
//        propertyInfo16.setType(String.class);
//        propertyInfos.add(propertyInfo16);
//        System.out.println("================================RecorderName = " + RecorderName);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        if (envelope != null) {
            if (envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
                result.setResult(false);
                return result;
            } else {
                SoapObject obj = (SoapObject) envelope.bodyIn;
                WsResult ws_result = Get_WS_Result(obj);
                return ws_result;
            }
        }
        return null;

    }


    //将string解析为mpiwc
    public static MpiWcBean op_Check_Commit_MW_Barcode(String X) {
        String webMethodName = "op_Check_Commit_MW_Barcode";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        PropertyInfo propertyInfo = new PropertyInfo();
        propertyInfo.setName("X");
        propertyInfo.setValue(X);
        propertyInfo.setType(String.class);

        propertyInfos.add(propertyInfo);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;

        MpiWcBean mw = new MpiWcBean();

        if (obj != null) {
            int count = obj.getPropertyCount();
            SoapObject obj2;
            for (int i = 0; i < count; i++) {
                obj2 = (SoapObject) obj.getProperty(i);


                mw.setResult(Boolean.parseBoolean(obj2.getProperty("Result").toString()));

                if (!mw.getResult()) {
                    mw.setErrorInfo(obj2.getProperty("ErrorInfo").toString());
                } else {
                    mw.setMPIWC_ID(Long.parseLong(obj2.getProperty("Mpiwc_ID").toString()));
                    mw.setMwName(obj2.getProperty("MwName").toString());
                    mw.setWc_ID(Integer.parseInt(obj2.getProperty("Wc_ID").toString()));
                    mw.setBu_ID(Integer.parseInt(obj2.getProperty("Bu_ID").toString()));
                    mw.setBuName(obj2.getProperty("BuName").toString());
                    //2025-04-13 john这里添加item_id，给辅料赋值使用
                    mw.setItem_ID(Integer.parseInt(obj2.getProperty("Item_ID").toString()));
                    // codex by john 2026-12-02 - 扫码进入计划时也带上计划日期，供出库前的非当天确认使用。
                    try {
                        Object mpiDate = obj2.getProperty("MPI_Date");
                        if (mpiDate != null) {
                            mw.setMPI_Date(mpiDate.toString());
                        }
                    } catch (Exception ignored) {
                    }

                }


            }

        }

        return mw;
    }

    //获取已经投料的内容，根据计划id?,包含备料相关信息
    public static List<PlannInnerDetailContainBackupEntity> opGetMWIssedItemsContainsBackup(Long mw_id) {
        String webMethodName = "Get_MW_Issued_Items_Contains_BackUp";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        PropertyInfo propertyInfo = new PropertyInfo();
        propertyInfo.setName("MW_ID");
        propertyInfo.setValue(mw_id);
        propertyInfo.setType(String.class);
        propertyInfos.add(propertyInfo);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;

        List<PlannInnerDetailContainBackupEntity> result;
        result = new ArrayList<>();


        if (obj != null) {
            int count = obj.getPropertyCount();
            SoapObject obj2;
            for (int i = 0; i < count; i++) {
                obj2 = (SoapObject) obj.getProperty(i);

                int countX = obj2.getPropertyCount();

                for (int xi = 0; xi < countX; xi++) {
                    SoapObject obj3;
                    obj3 = (SoapObject) obj2.getProperty(xi);

                    PlannInnerDetailContainBackupEntity im = new PlannInnerDetailContainBackupEntity();

                    im.setItem_ID(Long.parseLong(obj3.getProperty("Item_ID").toString()));
                    im.setIV_ID(Long.parseLong(obj3.getProperty("IV_ID").toString()));
                    im.setItemName(obj3.getProperty("ItemName").toString());
                    if (!obj3.getProperty("NextLocation").toString().equals("anyType{}")) {
                        im.setNextLocation(obj3.getProperty("NextLocation").toString());
                    } else {
                        im.setNextLocation("(无?)");
                    }
                    //im.setNextLotNo(obj3.getProperty("NextLotNo ").toString());
                    im.setSingleQty(Float.parseFloat(obj3.getProperty("SingleQty").toString()));
                    im.setNeedQty(Float.parseFloat(obj3.getProperty("NeedQty").toString()));
                    im.setIssuedQty(Float.parseFloat(obj3.getProperty("IssuedQty").toString()));
                    if (im.getIssuedQty() > im.getNeedQty()) {
                        im.setMoreQty(0);
                    } else {
                        im.setMoreQty(im.getNeedQty() - im.getIssuedQty());
                    }
                    im.setLastIssueMoment(obj3.getProperty("LastIssueMoment").toString());

                    String hasBackup = obj3.getProperty("hasBackUp").toString();
                    if (hasBackup == "true"){
                        im.setHasBackUp(true);
                    }else{
                        im.setHasBackUp(false);
                    }
//                    im.setHasBackUp(Boolean.parseBoolean(obj3.getProperty("hasBackUp").toString()));
                    String hrName = obj3.getProperty("HR_Name").toString();
                    if (hrName.contains("any")){
                        hrName = "";
                    }
//                    im.setHR_Name(obj3.getProperty("HR_Name").toString());
                    im.setHR_Name(hrName);
                    im.setBackUpQty(Float.parseFloat(obj3.getProperty("BackUpQty").toString()));

                    result.add(im);

                }

            }

        }

        return result;
    }

    //获取已经投料的内容，根据计划id?
    public static List<PlanInnerDetailEntity> opGetMWIssedItems(Long mw_id) {
        String webMethodName = "op_Get_MW_Issued_Items";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        PropertyInfo propertyInfo = new PropertyInfo();
        propertyInfo.setName("MW_ID");
        propertyInfo.setValue(mw_id);
        propertyInfo.setType(String.class);
        propertyInfos.add(propertyInfo);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;

        List<PlanInnerDetailEntity> result;
        result = new ArrayList<>();


        if (obj != null) {
            int count = obj.getPropertyCount();
            SoapObject obj2;
            for (int i = 0; i < count; i++) {
                obj2 = (SoapObject) obj.getProperty(i);

                int countX = obj2.getPropertyCount();

                for (int xi = 0; xi < countX; xi++) {
                    SoapObject obj3;
                    obj3 = (SoapObject) obj2.getProperty(xi);

                    PlanInnerDetailEntity im = new PlanInnerDetailEntity();

                    im.setItem_ID(Long.parseLong(obj3.getProperty("Item_ID").toString()));
                    im.setIV_ID(Long.parseLong(obj3.getProperty("IV_ID").toString()));
                    im.setItemName(obj3.getProperty("ItemName").toString());
                    if (!obj3.getProperty("NextLocation").toString().equals("anyType{}")) {
                        im.setNextLocation(obj3.getProperty("NextLocation").toString());
                    } else {
                        im.setNextLocation("(无?)");
                    }
                    //im.setNextLotNo(obj3.getProperty("NextLotNo ").toString());
                    im.setSingleQty(Float.parseFloat(obj3.getProperty("SingleQty").toString()));
                    im.setNeedQty(Float.parseFloat(obj3.getProperty("NeedQty").toString()));
                    im.setIssuedQty(Float.parseFloat(obj3.getProperty("IssuedQty").toString()));
                    if (im.getIssuedQty() > im.getNeedQty()) {
                        im.setMoreQty(0);
                    } else {
                        im.setMoreQty(im.getNeedQty() - im.getIssuedQty());
                    }
                    im.setLastIssueMoment(obj3.getProperty("LastIssueMoment").toString());

                    result.add(im);

                }

            }

        }

        return result;
    }


    //提交新的投料标签
    public static BoxItemEntity op_Check_Commit_MW_Issue_Item_Barcode(Long MW_ID, String X) {
        System.out.println("==op_Check_Commit_MW_Issue_Item_Barcode MW_ID =" + MW_ID + "  X = " + X);
        String webMethodName = "op_Check_Commit_MW_Issue_Item_Barcode";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        AddPropertyInfo(propertyInfos, "MW_ID", MW_ID);
        AddPropertyInfo(propertyInfos, "X", X);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;

        BoxItemEntity box_item = new BoxItemEntity();

        if (obj != null) {
            int count = obj.getPropertyCount();
            SoapObject obj2;
            for (int i = 0; i < count; i++) {
                obj2 = (SoapObject) obj.getProperty(i);


                box_item.setResult(Boolean.parseBoolean(obj2.getProperty("Result").toString()));

                if (!box_item.getResult()) {
                    box_item.setErrorInfo(obj2.getProperty("ErrorInfo").toString());
                } else {
                    fill_box_item(box_item, obj2);
//                    box_item.setItem_Unit(isNothing2String(obj.getProperty("Item_Unit"), ""));
                    box_item.setItem_Unit(isNothing2String(obj2.getProperty("Item_Unit"), ""));

                    /*box_item.setDIII_ID(Long.parseLong(obj2.getProperty("DIII_ID").toString()));
                    box_item.setSMT_ID(Long.parseLong(obj2.getProperty("SMT_ID").toString()));
                    box_item.setSMM_ID(Long.parseLong(obj2.getProperty("SMM_ID").toString()));
                    box_item.setSMLI_ID(Long.parseLong(obj2.getProperty("SMLI_ID").toString()));
                    box_item.setEntityID(Long.parseLong(obj2.getProperty("EntityID").toString()));
                    box_item.setEntityName(obj2.getProperty("EntityName").toString());
                    box_item.setLotID(Long.parseLong(obj2.getProperty("LotID").toString()));
                    box_item.setItem_ID(Long.parseLong(obj2.getProperty("Item_ID").toString()));
                    box_item.setIV_ID(Long.parseLong(obj2.getProperty("IV_ID").toString()));
                    box_item.setItemName(obj2.getProperty("ItemName").toString());
                    box_item.setQty(Float.parseFloat(obj2.getProperty("Qty").toString()));
                    box_item.setBu_ID(Integer.parseInt(obj2.getProperty("Bu_ID").toString()));
                    box_item.setBUName(obj2.getProperty("BuName").toString());
                    box_item.setLotNo(obj2.getProperty("LotNo").toString());
                    box_item.setIst_ID(Long.parseLong(obj2.getProperty("Ist_ID").toString()));
                    box_item.setSub_Ist_ID(Long.parseLong(obj2.getProperty("Sub_Ist_ID").toString()));*/
                }

                //int DataMemberCount = obj2.getPropertyCount();
                //for (int j=0; j<DataMemberCount;j++){
                //result.add(Boolean.parseBoolean(obj2.getProperty(j).toString()));
                //}
            }

        }

        return box_item;
    }

    public static BoxItemEntity op_Check_Commit_MW_Issue_Extra_Item_Barcode(Long MW_ID, String X) {
        String webMethodName = "op_Check_Commit_MW_Issue_Extra_Item_Barcode";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        AddPropertyInfo(propertyInfos, "MW_ID", MW_ID);
        AddPropertyInfo(propertyInfos, "X", X);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;

        BoxItemEntity box_item = new BoxItemEntity();
        if (obj != null) {
            int count = obj.getPropertyCount();
            SoapObject obj2;
            for (int i = 0; i < count; i++) {
                obj2 = (SoapObject) obj.getProperty(i);
                box_item.setResult(Boolean.parseBoolean(obj2.getProperty("Result").toString()));
                if (!box_item.getResult()) {
                    box_item.setErrorInfo(obj2.getProperty("ErrorInfo").toString());
                } else {
                    fill_box_item(box_item, obj2);

                    /*box_item.setDIII_ID(Long.parseLong(obj2.getProperty("DIII_ID").toString()));
                    box_item.setSMT_ID(Long.parseLong(obj2.getProperty("SMT_ID").toString()));
                    box_item.setSMM_ID(Long.parseLong(obj2.getProperty("SMM_ID").toString()));
                    box_item.setSMLI_ID(Long.parseLong(obj2.getProperty("SMLI_ID").toString()));
                    box_item.setEntityID(Long.parseLong(obj2.getProperty("EntityID").toString()));
                    box_item.setEntityName(obj2.getProperty("EntityName").toString());
                    box_item.setLotID(Long.parseLong(obj2.getProperty("LotID").toString()));
                    box_item.setItem_ID(Long.parseLong(obj2.getProperty("Item_ID").toString()));
                    box_item.setIV_ID(Long.parseLong(obj2.getProperty("IV_ID").toString()));
                    box_item.setItemName(obj2.getProperty("ItemName").toString());
                    box_item.setQty(Float.parseFloat(obj2.getProperty("Qty").toString()));
                    box_item.setBu_ID(Integer.parseInt(obj2.getProperty("Bu_ID").toString()));
                    box_item.setBUName(obj2.getProperty("BuName").toString());
                    box_item.setLotNo(obj2.getProperty("LotNo").toString());
                    box_item.setIst_ID(Long.parseLong(obj2.getProperty("Ist_ID").toString()));
                    box_item.setSub_Ist_ID(Long.parseLong(obj2.getProperty("Sub_Ist_ID").toString()));
                    */
                }
            }
        }

        return box_item;
    }

    //部门领料中解析物料
    public static BoxItemEntity op_Check_Commit_Inv_Out_Item_Barcode(int Bu_ID, String X) {

        System.out.println("************************** x = " + X);
        //// TODO: 2019/8/13 为测试Webservice而用，方法结束换回来
//        URL = "http://172.16.2.21:61272/Service.svc";
//        URL = "http://116.236.97.186:8001/Service.svc";
        String webMethodName = "op_Check_Commit_Inv_Out_Item_Barcode";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        AddPropertyInfo(propertyInfos, "Bu_ID", Bu_ID);
        AddPropertyInfo(propertyInfos, "X", X);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;

        BoxItemEntity box_item = new BoxItemEntity();

        if (obj != null) {
            int count = obj.getPropertyCount();
            SoapObject obj2;
            for (int i = 0; i < count; i++) {
                obj2 = (SoapObject) obj.getProperty(i);
                box_item.setResult(Boolean.parseBoolean(obj2.getProperty("Result").toString()));

                if (!box_item.getResult()) {
                    box_item.setErrorInfo(obj2.getProperty("ErrorInfo").toString());
                } else {
                    fill_box_item(box_item, obj2);
                }
            }
        }
        return box_item;
    }

    //todo

    private static void fill_box_item(BoxItemEntity box_item, SoapObject obj) {
        box_item.setDIII_ID(Long.parseLong(obj.getProperty("DIII_ID").toString()));
        box_item.setSMT_ID(Long.parseLong(obj.getProperty("SMT_ID").toString()));
        box_item.setSMM_ID(Long.parseLong(obj.getProperty("SMM_ID").toString()));
        box_item.setSMLI_ID(Long.parseLong(obj.getProperty("SMLI_ID").toString()));
        box_item.setEntityID(Long.parseLong(obj.getProperty("EntityID").toString()));
        box_item.setEntityName(obj.getProperty("EntityName").toString());
        box_item.setLotID(Long.parseLong(obj.getProperty("LotID").toString()));
        box_item.setLotNo(obj.getProperty("LotNo").toString());
        box_item.setItem_ID(Long.parseLong(obj.getProperty("Item_ID").toString()));
        box_item.setIV_ID(Long.parseLong(obj.getProperty("IV_ID").toString()));
        box_item.setItemName(obj.getProperty("ItemName").toString());
        box_item.setBoxQty(Float.parseFloat(obj.getProperty("BoxQty").toString()));
        box_item.setQty(Float.parseFloat(obj.getProperty("Qty").toString()));
        box_item.setBu_ID(Integer.parseInt(obj.getProperty("Bu_ID").toString()));
        box_item.setBuName(obj.getProperty("BuName").toString());
        box_item.setIst_ID(Long.parseLong(obj.getProperty("Ist_ID").toString()));
        box_item.setSub_Ist_ID(Long.parseLong(obj.getProperty("Sub_Ist_ID").toString()));
        box_item.setIstName(obj.getProperty("IstName").toString());
        // codex by john 2026-09-16 11:03 - BoxName/BoxNo/FreezeStatus 后端可能返回 null，改用 isNothing2String 兜底，避免空指针
        box_item.setBoxName(isNothing2String(obj.getProperty("BoxName"), ""));
        box_item.setBoxNo(isNothing2String(obj.getProperty("BoxNo"), ""));
        box_item.setFreezeStatus(isNothing2String(obj.getProperty("FreezeStatus"), ""));

        box_item.setLotDescription(isNothing2String(obj.getProperty("LotDescription"), ""));
        box_item.setSmlRemark(isNothing2String(obj.getProperty("SMLRemark"), ""));

        box_item.setManuLotNo(isNothing2String(obj.getProperty("ManuLotNo"), ""));
    }

    //解析返工出库 转成包装
    public static BoxItemEntity op_Check_Commit_WC_Return_Item_Barcode(String X) {
        String webMethodName = "op_Check_Commit_WC_Return_Barcode";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        AddPropertyInfo(propertyInfos, "X", X);
        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;

        BoxItemEntity box_item = new BoxItemEntity();
        if (obj != null) {
            int count = obj.getPropertyCount();
            SoapObject obj2;
            for (int i = 0; i < count; i++) {
                obj2 = (SoapObject) obj.getProperty(i);
                box_item.setResult(Boolean.parseBoolean(obj2.getProperty("Result").toString()));
                if (!box_item.getResult()) {
                    box_item.setErrorInfo(obj2.getProperty("ErrorInfo").toString());
                } else {
                    fill_box_item(box_item, obj2);
                    box_item.setSupplierID(Integer.parseInt(isNothing2String(obj2.getProperty("Supplier_ID"), "0")));
                }
            }
        }
        return box_item;
    }

    private static PropertyInfo getNewPropertyInfo(String Name, Object value) {
        PropertyInfo propertyInfo = new PropertyInfo();
        propertyInfo.setName(Name);
        propertyInfo.setValue(value);
        propertyInfo.setType(value.getClass());
        return propertyInfo;
    }

    public static void AddPropertyInfo(ArrayList<PropertyInfo> propertyInfos, String Name, Object Value) {
        PropertyInfo propertyInfo = getNewPropertyInfo(Name, Value);
        propertyInfos.add(propertyInfo);
    }

    public static WsResult op_Commit_MW_Issue_Item(Long MW_ID, BoxItemEntity bi, Date outDate, String scan_code) {
        String sqty = String.valueOf(bi.getQty());
//        WsResult Result = op_Commit_MW_Issue_Item(MW_ID, UserInfoEntity.ID, bi.getItem_ID(), bi.getIV_ID(), bi.getLotID(), bi.getLotNo(), bi.getIst_ID(), bi.getSub_Ist_ID(), bi.getSMLI_ID(), bi.getSMM_ID(), bi.getSMT_ID(), sqty);
        WsResult Result = op_Commit_MW_Issue_Item(MW_ID, UserSingleton.get().getHRID(), bi.getItem_ID(), bi.getIV_ID(), bi.getLotID(), bi.getLotNo(), bi.getIst_ID(), bi.getSub_Ist_ID(), bi.getSMLI_ID(), bi.getSMM_ID(), bi.getSMT_ID(), sqty, outDate, scan_code);

        return Result;
    }

    public static WsResult op_Commit_MW_Issue_Item_To_Backup(Long MW_ID, BoxItemEntity bi, Date outDate, String scan_code) {
        String sqty = String.valueOf(bi.getQty());
//        WsResult Result = op_Commit_MW_Issue_Item(MW_ID, UserInfoEntity.ID, bi.getItem_ID(), bi.getIV_ID(), bi.getLotID(), bi.getLotNo(), bi.getIst_ID(), bi.getSub_Ist_ID(), bi.getSMLI_ID(), bi.getSMM_ID(), bi.getSMT_ID(), sqty);
        WsResult Result = op_Commit_MW_Issue_Item_To_Backup(MW_ID, UserSingleton.get().getHRID(), bi.getItem_ID(), bi.getIV_ID(), bi.getLotID(), bi.getLotNo(), bi.getIst_ID(), bi.getSub_Ist_ID(), bi.getSMLI_ID(), bi.getSMM_ID(), bi.getSMT_ID(), sqty, outDate, scan_code);

        return Result;
    }

    //额外领料的备料
    public static WsResult op_Commit_MW_Issue_Item_To_Backup_EXtra(Long MW_ID, BoxItemEntity bi, Date outDate, String scan_code,String Remark) {
        String sqty = String.valueOf(bi.getQty());
//        WsResult Result = op_Commit_MW_Issue_Item(MW_ID, UserInfoEntity.ID, bi.getItem_ID(), bi.getIV_ID(), bi.getLotID(), bi.getLotNo(), bi.getIst_ID(), bi.getSub_Ist_ID(), bi.getSMLI_ID(), bi.getSMM_ID(), bi.getSMT_ID(), sqty);
        WsResult Result = op_Commit_MW_Issue_Item_To_Backup_Extra(MW_ID, UserSingleton.get().getHRID(), bi.getItem_ID(), bi.getIV_ID(), bi.getLotID(), bi.getLotNo(), bi.getIst_ID(), bi.getSub_Ist_ID(), bi.getSMLI_ID(), bi.getSMM_ID(), bi.getSMT_ID(), sqty, outDate, scan_code,Remark);

        return Result;
    }

//    Function op_Commit_MW_New_Issue_Item_Improve_Batch2(MW_ID As Long, Exer As Integer,
//                                                        MW_Out_ParamList As List(Of MW_Issue_Item_Out_Param),
//    Bu_ID As Integer, HR_Name As String) As Web_Answer

    public static WsResult op_Commit_MW_New_Issue_Item_Improve_Batch2(Long MW_ID, int Sender, List<MWIssueItemOutParam> mwIssueItemOutParamList) {
        String webMethodName = "op_Commit_MW_New_Issue_Item_Improve_Batch2";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        AddPropertyInfo(propertyInfos, "MW_ID", MW_ID);
        AddPropertyInfo(propertyInfos, "Exer", Sender);
//        AddPropertyInfo(propertyInfos,"MW_Out_ParamList",mwIssueItemOutParamList);

//        //// TODO: 6/17/26 这个单独添加
//        PropertyInfo listProperty = new PropertyInfo();
//        listProperty.setName("MW_Out_ParamList");
//        listProperty.setValue(mwIssueItemOutParamList);
//        listProperty.setType(MWIssueItemOutParam.class); // ✅ 不是 ArrayList.class
//
//        propertyInfos.add(listProperty);




        //// TODO: 6/18/26 上面的仍然序列化有问题
//        PropertyInfo ListProperty = new PropertyInfo();
//        ListProperty.setName("MW_Out_ParamList");
//
//// ✅ 修改点：把 List 转成 JSON 字符串
//        if (mwIssueItemOutParamList != null) {
//            ListProperty.setValue(JsonUtil.objectToJson(mwIssueItemOutParamList));
//        } else {
//            ListProperty.setValue("[]");
//        }
//        ListProperty.setType(String.class); // ✅ 类型改为 String
//        propertyInfos.add(ListProperty);


//        PropertyInfo ListProperty = new PropertyInfo();
//        ListProperty.setName("MW_Out_ParamList");
//        // 3. 使用 Vector 包装 List（KSOAP2 只认 Vector 作为数组载体）
//        Vector<MWIssueItemOutParam> vector = new Vector<>();
//        if (mwIssueItemOutParamList != null) {
//            vector.addAll(mwIssueItemOutParamList);
//        }
//
//// 4. 设置值为 Vector
//        ListProperty.setValue(vector);
//
//// 5. ⭐ 核心：类型必须是 MWIssueItemOutParam.class
//// 告诉 KSOAP2：这是一个 MWIssueItemOutParam 类型的数组
//        ListProperty.setType(MWIssueItemOutParam.class);
//
//// 6. 加入列表
//        propertyInfos.add(ListProperty);

        String paramJson = JsonUtil.objectToJson(mwIssueItemOutParamList);

        AddPropertyInfo(propertyInfos,"MW_Out_ParamListString",paramJson);


        AddPropertyInfo(propertyInfos, "Bu_ID", UserSingleton.get().getUserInfo().getBu_ID());
        AddPropertyInfo(propertyInfos, "HR_Name", UserSingleton.get().getHRName());


//        SoapSerializationEnvelope envelope = invokeSupplierWS_Special(propertyInfos, webMethodName);
        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;

        WsResult ws_result = Get_WS_Result(obj);

        return ws_result;
    }

    public static WsResult op_Commit_MW_New_Issue_Item_Improve_Batch3(Long MW_ID, int Sender, List<MWIssueItemOutParam> mwIssueItemOutParamList) {
        String webMethodName = "op_Commit_MW_New_Issue_Item_Improve_Batch3";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        AddPropertyInfo(propertyInfos, "MW_ID", MW_ID);
        AddPropertyInfo(propertyInfos, "Exer", Sender);
//        AddPropertyInfo(propertyInfos,"MW_Out_ParamList",mwIssueItemOutParamList);

//        //// TODO: 6/17/26 这个单独添加
//        PropertyInfo listProperty = new PropertyInfo();
//        listProperty.setName("MW_Out_ParamList");
//        listProperty.setValue(mwIssueItemOutParamList);
//        listProperty.setType(MWIssueItemOutParam.class); // ✅ 不是 ArrayList.class
//
//        propertyInfos.add(listProperty);




        //// TODO: 6/18/26 上面的仍然序列化有问题
//        PropertyInfo ListProperty = new PropertyInfo();
//        ListProperty.setName("MW_Out_ParamList");
//
//// ✅ 修改点：把 List 转成 JSON 字符串
//        if (mwIssueItemOutParamList != null) {
//            ListProperty.setValue(JsonUtil.objectToJson(mwIssueItemOutParamList));
//        } else {
//            ListProperty.setValue("[]");
//        }
//        ListProperty.setType(String.class); // ✅ 类型改为 String
//        propertyInfos.add(ListProperty);


//        PropertyInfo ListProperty = new PropertyInfo();
//        ListProperty.setName("MW_Out_ParamList");
//        // 3. 使用 Vector 包装 List（KSOAP2 只认 Vector 作为数组载体）
//        Vector<MWIssueItemOutParam> vector = new Vector<>();
//        if (mwIssueItemOutParamList != null) {
//            vector.addAll(mwIssueItemOutParamList);
//        }
//
//// 4. 设置值为 Vector
//        ListProperty.setValue(vector);
//
//// 5. ⭐ 核心：类型必须是 MWIssueItemOutParam.class
//// 告诉 KSOAP2：这是一个 MWIssueItemOutParam 类型的数组
//        ListProperty.setType(MWIssueItemOutParam.class);
//
//// 6. 加入列表
//        propertyInfos.add(ListProperty);

        String paramJson = JsonUtil.objectToJson(mwIssueItemOutParamList);

        AddPropertyInfo(propertyInfos,"MW_Out_ParamListString",paramJson);


        AddPropertyInfo(propertyInfos, "Bu_ID", UserSingleton.get().getUserInfo().getBu_ID());
        AddPropertyInfo(propertyInfos, "HR_Name", UserSingleton.get().getHRName());


//        SoapSerializationEnvelope envelope = invokeSupplierWS_Special(propertyInfos, webMethodName);
        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;

        WsResult ws_result = Get_WS_Result(obj);

        return ws_result;
    }

    public static WsResult queryMWBatch4BackupRows(long planId, int buId) {
        ArrayList<PropertyInfo> properties = new ArrayList<>();
        AddPropertyInfo(properties, "MW_ID", planId);
        AddPropertyInfo(properties, "Bu_ID", buId);
        return parseWebAnswer(invokeSupplierWS(properties, "op_Query_MW_Batch4_BackupRows"));
    }

    public static WsResult op_Commit_MW_New_Issue_Item_Improve_Batch4(Long MW_ID, int Sender, List<MWIssueItemOutParam> mwIssueItemOutParamList) {
        String webMethodName = "op_Commit_MW_New_Issue_Item_Improve_Batch4";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        AddPropertyInfo(propertyInfos, "MW_ID", MW_ID);
        AddPropertyInfo(propertyInfos, "Exer", Sender);

        String paramJson = JsonUtil.objectToJson(mwIssueItemOutParamList);
        AddPropertyInfo(propertyInfos, "MW_Out_ParamListString", paramJson);

        AddPropertyInfo(propertyInfos, "Bu_ID", UserSingleton.get().getUserInfo().getBu_ID());
        AddPropertyInfo(propertyInfos, "HR_Name", UserSingleton.get().getHRName());

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;

        WsResult ws_result = Get_WS_Result(obj);

        return ws_result;
    }


    /**
     * 从服务器获取当前应使用的 Batch 方法名，如 "Batch3" 或 "Batch4"。
     * 返回 null 表示获取失败，调用方应 fallback 到默认值。
     */
    public static String getCommitMWNewIssueItemImproveBatchMethod() {
        String webMethodName = "get_commit_MW_New_Issue_Item_Improve_Batch_Method";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        if (envelope == null || envelope.bodyIn == null) {
            return null;
        }
        SoapObject obj = (SoapObject) envelope.bodyIn;
        WsResult wsResult = Get_WS_Result(obj);
        if (wsResult.getResult()) {
            return wsResult.getErrorInfo();
        }
        return null;
    }

    public static WsResult op_Commit_MW_Issue_Item(Long MW_ID, int Sender, Long Item_ID, Long IV_ID, Long LotID, String LotNo, Long Ist_ID, Long Sub_Ist_ID, Long SMLI_ID, Long SMM_ID, Long SMT_ID, String Qty, Date outDate, String scanCode) {
        String webMethodName = "op_Commit_MW_New_Issue_Item";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        AddPropertyInfo(propertyInfos, "MW_ID", MW_ID);
        AddPropertyInfo(propertyInfos, "Exer", Sender);
        AddPropertyInfo(propertyInfos, "Item_ID", Item_ID);
        AddPropertyInfo(propertyInfos, "IV_ID", IV_ID);
        AddPropertyInfo(propertyInfos, "LotID", LotID);
        AddPropertyInfo(propertyInfos, "LotNo", LotNo);
        AddPropertyInfo(propertyInfos, "Ist_ID", Ist_ID);
        AddPropertyInfo(propertyInfos, "Sub_Ist_ID", Sub_Ist_ID);
        AddPropertyInfo(propertyInfos, "SMLI_ID", SMLI_ID);
        AddPropertyInfo(propertyInfos, "SMM_ID", SMM_ID);
        AddPropertyInfo(propertyInfos, "SMT_ID", SMT_ID);
        AddPropertyInfo(propertyInfos, "Qty", Qty);
        AddPropertyInfo(propertyInfos, "AcDate", outDate);

        AddPropertyInfo(propertyInfos, "Scan_Code", scanCode);
        AddPropertyInfo(propertyInfos, "Bu_ID", UserSingleton.get().getUserInfo().getBu_ID());
        AddPropertyInfo(propertyInfos, "HR_Name", UserSingleton.get().getHRName());

        System.out.println("================ MW_ID = " + MW_ID + " exer = " + Sender + " item_id = " + Item_ID);
        System.out.println("================ IV_ID = " + IV_ID + " LotID = " + LotID + " LotNo = " + LotNo);
        System.out.println("================ Ist_ID = " + Ist_ID + " Sub_Ist_ID = " + Sub_Ist_ID + " SMLI_ID = " + SMLI_ID);
        System.out.println("================ SMM_ID = " + SMM_ID + " SMT_ID = " + SMT_ID + " Qty = " + Qty + " acdate = " + outDate);


        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;

        WsResult ws_result = Get_WS_Result(obj);

        return ws_result;
    }


//    投料出库到备料区
    public static WsResult op_Commit_MW_Issue_Item_To_Backup(Long MW_ID, int Sender, Long Item_ID, Long IV_ID, Long LotID, String LotNo, Long Ist_ID, Long Sub_Ist_ID, Long SMLI_ID, Long SMM_ID, Long SMT_ID, String Qty, Date outDate, String scanCode) {
        String webMethodName = "Handle_MW_Issues_Out_To_Backup_Area";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        AddPropertyInfo(propertyInfos, "MW_ID", MW_ID);
        AddPropertyInfo(propertyInfos, "Exer", Sender);
        AddPropertyInfo(propertyInfos, "Item_ID", Item_ID);
        AddPropertyInfo(propertyInfos, "IV_ID", IV_ID);
        AddPropertyInfo(propertyInfos, "LotID", LotID);
        AddPropertyInfo(propertyInfos, "LotNo", LotNo);
        AddPropertyInfo(propertyInfos, "Ist_ID", Ist_ID);
        AddPropertyInfo(propertyInfos, "Sub_Ist_ID", Sub_Ist_ID);
        AddPropertyInfo(propertyInfos, "SMLI_ID", SMLI_ID);
        AddPropertyInfo(propertyInfos, "SMM_ID", SMM_ID);
        AddPropertyInfo(propertyInfos, "SMT_ID", SMT_ID);
        AddPropertyInfo(propertyInfos, "Qty", Qty);
        AddPropertyInfo(propertyInfos, "AcDate", outDate);

        AddPropertyInfo(propertyInfos, "Scan_Code", scanCode);
        AddPropertyInfo(propertyInfos, "Bu_ID", UserSingleton.get().getUserInfo().getBu_ID());
        AddPropertyInfo(propertyInfos, "HR_Name", UserSingleton.get().getHRName());

        System.out.println("================ MW_ID = " + MW_ID + " exer = " + Sender + " item_id = " + Item_ID);
        System.out.println("================ IV_ID = " + IV_ID + " LotID = " + LotID + " LotNo = " + LotNo);
        System.out.println("================ Ist_ID = " + Ist_ID + " Sub_Ist_ID = " + Sub_Ist_ID + " SMLI_ID = " + SMLI_ID);
        System.out.println("================ SMM_ID = " + SMM_ID + " SMT_ID = " + SMT_ID + " Qty = " + Qty + " acdate = " + outDate);


        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;

        WsResult ws_result = Get_WS_Result(obj);

        return ws_result;
    }




    //    投料出库到备料区
    public static WsResult op_Commit_MW_Issue_Item_To_Backup_Extra(Long MW_ID, int Sender, Long Item_ID, Long IV_ID, Long LotID, String LotNo, Long Ist_ID, Long Sub_Ist_ID, Long SMLI_ID, Long SMM_ID, Long SMT_ID, String Qty, Date outDate, String scanCode, String Remark) {
        String webMethodName = "Handle_MW_Issues_Extra_Out_To_Backup_Area";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        AddPropertyInfo(propertyInfos, "MW_ID", MW_ID);
        AddPropertyInfo(propertyInfos, "Exer", Sender);
        AddPropertyInfo(propertyInfos, "Item_ID", Item_ID);
        AddPropertyInfo(propertyInfos, "IV_ID", IV_ID);
        AddPropertyInfo(propertyInfos, "LotID", LotID);
        AddPropertyInfo(propertyInfos, "LotNo", LotNo);
        AddPropertyInfo(propertyInfos, "Ist_ID", Ist_ID);
        AddPropertyInfo(propertyInfos, "Sub_Ist_ID", Sub_Ist_ID);
        AddPropertyInfo(propertyInfos, "SMLI_ID", SMLI_ID);
        AddPropertyInfo(propertyInfos, "SMM_ID", SMM_ID);
        AddPropertyInfo(propertyInfos, "SMT_ID", SMT_ID);
        AddPropertyInfo(propertyInfos, "Qty", Qty);
        //extra 这里多一remark
        AddPropertyInfo(propertyInfos, "Remark", Remark);


        AddPropertyInfo(propertyInfos, "AcDate", outDate);

        AddPropertyInfo(propertyInfos, "Scan_Code", scanCode);
        AddPropertyInfo(propertyInfos, "Bu_ID", UserSingleton.get().getUserInfo().getBu_ID());
        AddPropertyInfo(propertyInfos, "HR_Name", UserSingleton.get().getHRName());

        System.out.println("================ MW_ID = " + MW_ID + " exer = " + Sender + " item_id = " + Item_ID);
        System.out.println("================ IV_ID = " + IV_ID + " LotID = " + LotID + " LotNo = " + LotNo);
        System.out.println("================ Ist_ID = " + Ist_ID + " Sub_Ist_ID = " + Sub_Ist_ID + " SMLI_ID = " + SMLI_ID + " scancode = " + scanCode) ;
        System.out.println("================ SMM_ID = " + SMM_ID + " SMT_ID = " + SMT_ID + " Qty = " + Qty + " acdate = " + outDate + " Remark = " + Remark);

        // codex by john 2026-09-04 13:28 - 单独给额外领料备料方法加 SoapFault/异常兜底，不影响通用 op_Commit_MW_Issue_Item_To_Backup
        try {
            SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
            if (envelope != null && envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
                result.setResult(false);
                return result;
            }
            SoapObject obj = (SoapObject) envelope.bodyIn;
            WsResult ws_result = Get_WS_Result(obj);
            return ws_result;
        } catch (Exception e) {
            WsResult result = new WsResult();
            result.setResult(false);
            result.setErrorInfo(e.getMessage());
            return result;
        }
    }


//    Function Handle_MW_Issues_Out_To_Backup_Area(MW_ID As Long, Exer As Integer,
//                                                 Item_ID As Long, IV_ID As Long,
//                                                 LotID As Long, LotNo As String,
//                                                 Ist_ID As Long, Sub_Ist_ID As Long,
//                                                 SMLI_ID As Long, SMM_ID As Long, SMT_ID As Long,
//                                                 Qty As String, AcDate As Date， Scan_Code As String, Bu_ID As Integer, HR_Name As String) As Web_Answer

    public static WsResult op_Commit_MW_Issue_Extra_Item(Long MW_ID, BoxItemEntity bi, String remark, Date outDate, String scanCode) {
        String sqty = String.valueOf(bi.getQty());
//        WsResult Result = op_Commit_MW_Issue_Extra_Item(MW_ID, UserInfoEntity.ID, bi.getItem_ID(), bi.getIV_ID(), bi.getLotID(), bi.getLotNo(), bi.getIst_ID(), bi.getSub_Ist_ID(), bi.getSMLI_ID(), bi.getSMM_ID(), bi.getSMT_ID(), sqty);
        WsResult Result = op_Commit_MW_Issue_Extra_Item(MW_ID, UserSingleton.get().getHRID(), bi.getItem_ID(), bi.getIV_ID(), bi.getLotID(), bi.getLotNo(), bi.getIst_ID(), bi.getSub_Ist_ID(), bi.getSMLI_ID(), bi.getSMM_ID(), bi.getSMT_ID(), sqty, remark, outDate, scanCode);
        return Result;
    }

    public static WsResult op_Commit_MW_Issue_Extra_Item(Long MW_ID, int Sender, Long Item_ID, Long IV_ID, Long LotID, String LotNo, Long Ist_ID, Long Sub_Ist_ID, Long SMLI_ID, Long SMM_ID, Long SMT_ID, String Qty, String remark, Date outDate, String scanCode) {
        String webMethodName = "op_Commit_MW_New_Issue_Extra_Item";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        AddPropertyInfo(propertyInfos, "MW_ID", MW_ID);
        AddPropertyInfo(propertyInfos, "Exer", Sender);
        AddPropertyInfo(propertyInfos, "Item_ID", Item_ID);
        AddPropertyInfo(propertyInfos, "IV_ID", IV_ID);
        AddPropertyInfo(propertyInfos, "LotID", LotID);
        AddPropertyInfo(propertyInfos, "LotNo", LotNo);
        AddPropertyInfo(propertyInfos, "Ist_ID", Ist_ID);
        AddPropertyInfo(propertyInfos, "Sub_Ist_ID", Sub_Ist_ID);
        AddPropertyInfo(propertyInfos, "SMLI_ID", SMLI_ID);
        AddPropertyInfo(propertyInfos, "SMM_ID", SMM_ID);
        AddPropertyInfo(propertyInfos, "SMT_ID", SMT_ID);
        AddPropertyInfo(propertyInfos, "Qty", Qty);
        AddPropertyInfo(propertyInfos, "Remark", remark);
        AddPropertyInfo(propertyInfos, "AcDate", outDate);

        AddPropertyInfo(propertyInfos, "Scan_Code", scanCode);
        AddPropertyInfo(propertyInfos, "Bu_ID", UserSingleton.get().getUserInfo().getBu_ID());
        AddPropertyInfo(propertyInfos, "HR_Name", UserSingleton.get().getHRName());

        System.out.println("op_Commit_MW_New_Issue_Extra_Item MW_ID = " + MW_ID + " Exer=" + Sender + " item_id = " + Item_ID + " IV_ID=" + IV_ID);
        System.out.println("op_Commit_MW_New_Issue_Extra_Item LotID = " + LotID + " LotNo=" + LotNo + " Ist_ID=" + Ist_ID);
        System.out.println("op_Commit_MW_New_Issue_Extra_Item Sub_Ist_ID = " + Sub_Ist_ID + " SMLI_ID = " + SMLI_ID + " SMM_ID=" + SMM_ID);
        System.out.println("op_Commit_MW_New_Issue_Extra_Item SMT_ID = " + SMT_ID + " Qty = " + Qty + " Remark=" + remark + " acDate = " + outDate.getTime());

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;

        WsResult ws_result = Get_WS_Result(obj);

        return ws_result;

    }

    //额外备料的出库，包含一些状态的刷新处理，因额外出库旧系统与新系统可能都在用，这里先不作统一
    public static WsResult op_Commit_MW_Issue_Extra_Item_ForBackUp(Long MW_ID, int Sender, Long Item_ID, Long IV_ID, Long LotID, String LotNo, Long Ist_ID, Long Sub_Ist_ID, Long SMLI_ID, Long SMM_ID, Long SMT_ID, String Qty, String remark, Date outDate, String scanCode) {
        // codex by john 2026-09-08 16:36 - 服务端 WSDL 操作名是 op_Commit_MW_New_Issue_Extra_Item_ForBackUp，少了 New 会报 ActionNotSupported
        String webMethodName = "op_Commit_MW_New_Issue_Extra_Item_ForBackUp";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        AddPropertyInfo(propertyInfos, "MW_ID", MW_ID);
        AddPropertyInfo(propertyInfos, "Exer", Sender);
        AddPropertyInfo(propertyInfos, "Item_ID", Item_ID);
        AddPropertyInfo(propertyInfos, "IV_ID", IV_ID);
        AddPropertyInfo(propertyInfos, "LotID", LotID);
        AddPropertyInfo(propertyInfos, "LotNo", LotNo);
        AddPropertyInfo(propertyInfos, "Ist_ID", Ist_ID);
        AddPropertyInfo(propertyInfos, "Sub_Ist_ID", Sub_Ist_ID);
        AddPropertyInfo(propertyInfos, "SMLI_ID", SMLI_ID);
        AddPropertyInfo(propertyInfos, "SMM_ID", SMM_ID);
        AddPropertyInfo(propertyInfos, "SMT_ID", SMT_ID);
        AddPropertyInfo(propertyInfos, "Qty", Qty);
        AddPropertyInfo(propertyInfos, "Remark", remark);
        AddPropertyInfo(propertyInfos, "AcDate", outDate);

        AddPropertyInfo(propertyInfos, "Scan_Code", scanCode);
        AddPropertyInfo(propertyInfos, "Bu_ID", UserSingleton.get().getUserInfo().getBu_ID());
        AddPropertyInfo(propertyInfos, "HR_Name", UserSingleton.get().getHRName());

        System.out.println("op_Commit_MW_Issue_Extra_Item_ForBackUp MW_ID = " + MW_ID + " Exer=" + Sender + " item_id = " + Item_ID + " IV_ID=" + IV_ID);
        System.out.println("op_Commit_MW_Issue_Extra_Item_ForBackUp LotID = " + LotID + " LotNo=" + LotNo + " Ist_ID=" + Ist_ID);
        System.out.println("op_Commit_MW_Issue_Extra_Item_ForBackUp Sub_Ist_ID = " + Sub_Ist_ID + " SMLI_ID = " + SMLI_ID + " SMM_ID=" + SMM_ID);
        System.out.println("op_Commit_MW_Issue_Extra_Item_ForBackUp SMT_ID = " + SMT_ID + " Qty = " + Qty + " Remark=" + remark + " acDate = " + outDate.getTime());

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;

        WsResult ws_result = Get_WS_Result(obj);

        return ws_result;

    }


//    public static WsResult op_Commit_Dep_Out_Item(int Bu_ID, HashMap<String, String> SelectDep, HashMap<String, String> SelectReaseach, BoxItemEntity bi) {
//        String sqty = String.valueOf(bi.getQty());
//
//        String webMethodName = "op_Commit_Dep_Out_Item";
//        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
//
//        AddPropertyInfo(propertyInfos, "Bu_ID", Bu_ID);
//        AddPropertyInfo(propertyInfos, "Exer", UserInfoEntity.ID);
//        AddPropertyInfo(propertyInfos, "EntityID", Long.valueOf(SelectDep.get("Department_ID")));
//        AddPropertyInfo(propertyInfos, "EntityName", SelectDep.get("Department_Name"));
//        AddPropertyInfo(propertyInfos, "Fi_Product_Type_ID", Integer.valueOf(SelectReaseach.get("FiPT_ID")));
//        AddPropertyInfo(propertyInfos, "Fi_Product_Status_ID", Integer.valueOf(SelectReaseach.get("FSPD_ID")));
//        AddPropertyInfo(propertyInfos, "Out_Product_ID", Long.valueOf(SelectReaseach.get("Product_ID")));
//        AddPropertyInfo(propertyInfos, "Out_Program_ID", Long.valueOf(SelectReaseach.get("Program_ID")));
//
//        AddPropertyInfo(propertyInfos, "Item_ID", bi.getItem_ID());
//        AddPropertyInfo(propertyInfos, "IV_ID", bi.getIV_ID());
//        AddPropertyInfo(propertyInfos, "LotID", bi.getLotID());
//        AddPropertyInfo(propertyInfos, "LotNo", bi.getLotNo());
//        AddPropertyInfo(propertyInfos, "Ist_ID", bi.getIst_ID());
//        AddPropertyInfo(propertyInfos, "Sub_Ist_ID", bi.getSub_Ist_ID());
//        AddPropertyInfo(propertyInfos, "SMLI_ID", bi.getSMLI_ID());
//        AddPropertyInfo(propertyInfos, "SMM_ID", bi.getSMM_ID());
//        AddPropertyInfo(propertyInfos, "SMT_ID", bi.getSMT_ID());
//
//        AddPropertyInfo(propertyInfos, "Qty", sqty);
//
//        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
//        SoapObject obj = (SoapObject) envelope.bodyIn;
//
//        WsResult ws_result = Get_WS_Result(obj);
//
//        return ws_result;
//    }

    //成品扫非托盘部门领料
    public static WsResult opProductDepNotPalletIssue(int Bu_ID, DepartmentBean departmentBean,  long boxID, int Qty,String remark,String currentNRDMItemSubNumber,int FiPTID) {
        String webMethodName = "op_Product_Dept_Not_Pallet_Issue";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        AddPropertyInfo(propertyInfos, "SenderID", UserSingleton.get().getHRID());
        AddPropertyInfo(propertyInfos, "Bu_ID", Bu_ID);
        AddPropertyInfo(propertyInfos, "Dep_ID", departmentBean.getDepartmentID());
        AddPropertyInfo(propertyInfos, "Box_ID", boxID);

//        AddPropertyInfo(propertyInfos, "Exer", UserInfoEntity.ID);
//        if (departmentBean != null) {
//            AddPropertyInfo(propertyInfos, "EntityID", departmentBean.getDepartmentID());
//            AddPropertyInfo(propertyInfos, "EntityName", departmentBean.getDepartmentName());
//        }
//        if (researchItemBean != null) {
//            AddPropertyInfo(propertyInfos, "Fi_Product_Type_ID", researchItemBean.getFiPTID());
//            AddPropertyInfo(propertyInfos, "Fi_Product_Status_ID", researchItemBean.getFSPDID());
//            AddPropertyInfo(propertyInfos, "Out_Product_ID", researchItemBean.getProductID());
//            AddPropertyInfo(propertyInfos, "Out_Program_ID", researchItemBean.getProgramID());
//        }
        AddPropertyInfo(propertyInfos, "Qty", Qty);
        AddPropertyInfo(propertyInfos, "Remark", remark);
        AddPropertyInfo(propertyInfos, "Fi_Product_Type_ID", FiPTID );
        AddPropertyInfo(propertyInfos, "Fi_Product_Item_Sub", currentNRDMItemSubNumber);
        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;
        WsResult ws_result = Get_WS_Result(obj);
        return ws_result;
    }


    //部门领料的出库？
    public static WsResult op_Commit_Dep_Out_Item(int Bu_ID, DepartmentBean departmentBean, ResearchItemBean researchItemBean, BoxItemEntity boxItemEntity, String remark,String currentNRDMItemSubNumber,int FiPTID ) {
        String sqty = String.valueOf(boxItemEntity.getQty());
        String webMethodName = "op_Commit_Dep_Out_Item";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        AddPropertyInfo(propertyInfos, "Bu_ID", Bu_ID);
//        AddPropertyInfo(propertyInfos, "Exer", UserInfoEntity.ID);
        AddPropertyInfo(propertyInfos, "Exer", UserSingleton.get().getHRID());
        if (departmentBean != null) {
            AddPropertyInfo(propertyInfos, "EntityID", departmentBean.getDepartmentID());
            AddPropertyInfo(propertyInfos, "EntityName", departmentBean.getDepartmentName());
        }
//        2026-07-28 john这里作一处理，如果
            AddPropertyInfo(propertyInfos, "Fi_Product_Type_ID", FiPTID);
        if (researchItemBean != null) {
//            AddPropertyInfo(propertyInfos, "Fi_Product_Type_ID", researchItemBean.getFiPTID());
            AddPropertyInfo(propertyInfos, "Fi_Product_Status_ID", researchItemBean.getFSPDID());
            AddPropertyInfo(propertyInfos, "Out_Product_ID", researchItemBean.getProductID());
            AddPropertyInfo(propertyInfos, "Out_Program_ID", researchItemBean.getProgramID());
        }
        if (boxItemEntity != null) {
            AddPropertyInfo(propertyInfos, "Item_ID", boxItemEntity.getItem_ID());
            AddPropertyInfo(propertyInfos, "IV_ID", boxItemEntity.getIV_ID());
            AddPropertyInfo(propertyInfos, "LotID", boxItemEntity.getLotID());
            AddPropertyInfo(propertyInfos, "LotNo", boxItemEntity.getLotNo());
            AddPropertyInfo(propertyInfos, "Ist_ID", boxItemEntity.getIst_ID());
            AddPropertyInfo(propertyInfos, "Sub_Ist_ID", boxItemEntity.getSub_Ist_ID());
            AddPropertyInfo(propertyInfos, "SMLI_ID", boxItemEntity.getSMLI_ID());
            AddPropertyInfo(propertyInfos, "SMM_ID", boxItemEntity.getSMM_ID());
            AddPropertyInfo(propertyInfos, "SMT_ID", boxItemEntity.getSMT_ID());


        }
        AddPropertyInfo(propertyInfos, "Qty", sqty);
        AddPropertyInfo(propertyInfos, "Remark", remark);

        AddPropertyInfo(propertyInfos, "Fi_Product_Item_Sub", currentNRDMItemSubNumber);
        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;
        WsResult ws_result = Get_WS_Result(obj);
        return ws_result;
    }

    public static WsResult op_Commit_Return_Item(BoxItemEntity bi, String remark) {
//        WsResult Result = op_Commit_Return_Item(UserInfoEntity.ID, bi.getDIII_ID());
        String qty = String.valueOf(bi.getQty());
        WsResult Result = op_Commit_Return_Item(UserSingleton.get().getHRID(), bi.getDIII_ID(), qty, remark);
        return Result;
    }

    public static WsResult op_Commit_Return_Item(int Sender, Long DIII_ID, String qty, String remark) {
        String webMethodName = "op_Commit_Return_Item";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        AddPropertyInfo(propertyInfos, "Exer", Sender);
        AddPropertyInfo(propertyInfos, "DIII_ID", DIII_ID);
        AddPropertyInfo(propertyInfos, "Qty", qty);
        AddPropertyInfo(propertyInfos, "Remark", remark);


        WsResult ws_result;

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;


        ws_result = Get_WS_Result(obj);

        return ws_result;
    }


    public static Boolean op_Test(double Qty) {
        String webMethodName = "op_Test";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        PropertyInfo propertyInfo = new PropertyInfo();
        propertyInfo.setName("Qty");
        propertyInfo.setValue(String.valueOf(Qty));
        propertyInfo.setType(String.class);
        propertyInfos.add(propertyInfo);


        Boolean result = false;

        SoapPrimitive response = null;
        try {
            SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
            response = (SoapPrimitive) envelope.getResponse();
        } catch (SoapFault soapFault) {
            soapFault.printStackTrace();
        }
        if (response != null) {
            result = Boolean.parseBoolean(response.toString());
        }

        return result;
    }



    //移动库位,备料系统 中使用
    public static BoxItemEntity op_Check_Commit_Move_Item_Barcode_For_BackUp(String X) {
//        String webMethodName = "op_Check_Commit_Inv_Barcode";
//         为方便一些同公司零件调拨后的bu_id问题，作此处理
//// TODO: 11/6/24 webservice还未完善，暂恢复原来
        String webMethodName = "op_Check_Commit_Inv_Barcode_For_Move_For_BackUp";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        AddPropertyInfo(propertyInfos, "Bu_ID", UserSingleton.get().getUserInfo().getBu_ID());
        AddPropertyInfo(propertyInfos, "X", X);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;

        BoxItemEntity box_item = new BoxItemEntity();

        if (obj != null) {
            int count = obj.getPropertyCount();
            SoapObject obj2;
            for (int i = 0; i < count; i++) {
                obj2 = (SoapObject) obj.getProperty(i);

                box_item.setResult(Boolean.parseBoolean(obj2.getProperty("Result").toString()));

                if (!box_item.getResult()) {
                    box_item.setErrorInfo(obj2.getProperty("ErrorInfo").toString());
                } else {

                    fill_box_item(box_item, obj2);
                    //这个有点特别
//                    box_item.setOldIstName(obj2.getProperty("IstName").toString());
                    box_item.setOldIstName(obj2.getProperty("OldIstName").toString());
                    //2021-09-14  移库时的建议库位在IstName里存放
//                    box_item.setIstName(""); //'新位置还没设置
                    box_item.setIst_ID(0);

                    /*
                    box_item.setDIII_ID(Long.parseLong(obj2.getProperty("DIII_ID").toString()));
                    box_item.setSMT_ID(Long.parseLong(obj2.getProperty("SMT_ID").toString()));
                    box_item.setSMM_ID(Long.parseLong(obj2.getProperty("SMM_ID").toString()));
                    box_item.setSMLI_ID(Long.parseLong(obj2.getProperty("SMLI_ID").toString()));
                    //box_item.setEntityID(Long.parseLong(obj2.getProperty("EntityID").toString()));
                    //box_item.setEntityName(obj2.getProperty("EntityName").toString());
                    //box_item.setLotID(Long.parseLong(obj2.getProperty("LotID").toString()));
                    box_item.setItem_ID(Long.parseLong(obj2.getProperty("Item_ID").toString()));
                    box_item.setIV_ID(Long.parseLong(obj2.getProperty("IV_ID").toString()));
                    box_item.setItemName(obj2.getProperty("ItemName").toString());
                    box_item.setQty(Float.parseFloat(obj2.getProperty("Qty").toString()));
                    //box_item.setBu_ID(Integer.parseInt(obj2.getProperty("Bu_ID").toString()));
                    //box_item.setBUName(obj2.getProperty("BuName").toString());

                    */

                }

            }

        }

        return box_item;
    }

    //移动库位
    public static BoxItemEntity op_Check_Commit_Move_Item_Barcode(String X) {
//        String webMethodName = "op_Check_Commit_Inv_Barcode";
//         为方便一些同公司零件调拨后的bu_id问题，作此处理
//// TODO: 11/6/24 webservice还未完善，暂恢复原来
        String webMethodName = "op_Check_Commit_Inv_Barcode_For_Move";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        AddPropertyInfo(propertyInfos, "Bu_ID", UserSingleton.get().getUserInfo().getBu_ID());
        AddPropertyInfo(propertyInfos, "X", X);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;

        BoxItemEntity box_item = new BoxItemEntity();

        if (obj != null) {
            int count = obj.getPropertyCount();
            SoapObject obj2;
            for (int i = 0; i < count; i++) {
                obj2 = (SoapObject) obj.getProperty(i);

                box_item.setResult(Boolean.parseBoolean(obj2.getProperty("Result").toString()));

                if (!box_item.getResult()) {
                    box_item.setErrorInfo(obj2.getProperty("ErrorInfo").toString());
                } else {

                    fill_box_item(box_item, obj2);
                    //这个有点特别
//                    box_item.setOldIstName(obj2.getProperty("IstName").toString());
                    box_item.setOldIstName(obj2.getProperty("OldIstName").toString());
                    //2021-09-14  移库时的建议库位在IstName里存放
//                    box_item.setIstName(""); //'新位置还没设置
                    box_item.setIst_ID(0);

                    /*
                    box_item.setDIII_ID(Long.parseLong(obj2.getProperty("DIII_ID").toString()));
                    box_item.setSMT_ID(Long.parseLong(obj2.getProperty("SMT_ID").toString()));
                    box_item.setSMM_ID(Long.parseLong(obj2.getProperty("SMM_ID").toString()));
                    box_item.setSMLI_ID(Long.parseLong(obj2.getProperty("SMLI_ID").toString()));
                    //box_item.setEntityID(Long.parseLong(obj2.getProperty("EntityID").toString()));
                    //box_item.setEntityName(obj2.getProperty("EntityName").toString());
                    //box_item.setLotID(Long.parseLong(obj2.getProperty("LotID").toString()));
                    box_item.setItem_ID(Long.parseLong(obj2.getProperty("Item_ID").toString()));
                    box_item.setIV_ID(Long.parseLong(obj2.getProperty("IV_ID").toString()));
                    box_item.setItemName(obj2.getProperty("ItemName").toString());
                    box_item.setQty(Float.parseFloat(obj2.getProperty("Qty").toString()));
                    //box_item.setBu_ID(Integer.parseInt(obj2.getProperty("Bu_ID").toString()));
                    //box_item.setBUName(obj2.getProperty("BuName").toString());

                    */

                }

            }

        }

        return box_item;
    }

    //盘点，扫描包装条码
    public static BoxItemEntity op_Check_Stock_Item_Barcode(int Bu_ID, String X) {
        String webMethodName = "op_Commit_Check_Stock_Barcode";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        AddPropertyInfo(propertyInfos, "Bu_ID", Bu_ID);
        AddPropertyInfo(propertyInfos, "X", X);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;
        BoxItemEntity box_item = new BoxItemEntity();

        if (obj != null) {
            int count = obj.getPropertyCount();
            SoapObject obj2;
            for (int i = 0; i < count; i++) {
                obj2 = (SoapObject) obj.getProperty(i);
                box_item.setResult(Boolean.parseBoolean(obj2.getProperty("Result").toString()));
                if (!box_item.getResult()) {
                    box_item.setErrorInfo(obj2.getProperty("ErrorInfo").toString());
                } else {
                    fill_box_item(box_item, obj2);
                }
            }
        }
        return box_item;
    }

    public static BoxItemEntity op_Check_Stock_Item_Barcode_V2(String X) {
        String webMethodName = "op_Commit_Check_Stock_Barcode_V2";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        AddPropertyInfo(propertyInfos, "X", X);
        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;
        BoxItemEntity box_item = new BoxItemEntity();

        if (obj != null) {
            int count = obj.getPropertyCount();
            SoapObject obj2;
            for (int i = 0; i < count; i++) {
                obj2 = (SoapObject) obj.getProperty(i);
                box_item.setResult(Boolean.parseBoolean(obj2.getProperty("Result").toString()));
                if (!box_item.getResult()) {
                    box_item.setErrorInfo(obj2.getProperty("ErrorInfo").toString());
                } else {
                    fill_box_item(box_item, obj2);
                }
            }
        }
        return box_item;
    }

    public static BoxItemEntity op_Check_Commit_Item_Wujin(String X) {
        String webMethodName = "op_Check_Commit_Item_Wujin";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        AddPropertyInfo(propertyInfos, "X", X);
        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;
        BoxItemEntity box_item = new BoxItemEntity();

        if (obj != null) {
            int count = obj.getPropertyCount();
            SoapObject obj2;
            for (int i = 0; i < count; i++) {
                obj2 = (SoapObject) obj.getProperty(i);
                box_item.setResult(Boolean.parseBoolean(obj2.getProperty("Result").toString()));
                if (!box_item.getResult()) {
                    box_item.setErrorInfo(obj2.getProperty("ErrorInfo").toString());
                } else {
                    fill_box_item(box_item, obj2);
                }
            }
        }
        return box_item;
    }

    public static WsResult op_Commit_Stock_Result(String Exer_Name, int CI_ID, int Bu_ID, String X,
                                                  Long Ist_ID, Long Sub_Ist_ID, Long SMT_ID, Long SMM_ID, Long SMLI_ID,
                                                  Long LotID, String Qty, String remark) {
        String webMethodName = "op_Commit_Check_Stock_Save";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        AddPropertyInfo(propertyInfos, "Exer_Name", Exer_Name);
        AddPropertyInfo(propertyInfos, "CI_ID", CI_ID);
        AddPropertyInfo(propertyInfos, "Bu_ID", Bu_ID);
        AddPropertyInfo(propertyInfos, "X", X);
        AddPropertyInfo(propertyInfos, "Ist_ID", Ist_ID);
        AddPropertyInfo(propertyInfos, "Sub_Ist_ID", Sub_Ist_ID);
        AddPropertyInfo(propertyInfos, "SMT_ID", SMT_ID);
        AddPropertyInfo(propertyInfos, "SMM_ID", SMM_ID);
        AddPropertyInfo(propertyInfos, "SMLI_ID", SMLI_ID);
        AddPropertyInfo(propertyInfos, "LotID", LotID);
        AddPropertyInfo(propertyInfos, "Qty", Qty);
        AddPropertyInfo(propertyInfos, "Remark", remark);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;

        return getWS_Result(obj);

    }


    public static WsResult op_Commit_Stock_Result_V2(String Exer_Name, int CI_ID, String X,
                                                     Long Ist_ID, Long Sub_Ist_ID, Long SMT_ID, Long SMM_ID, Long SMLI_ID,
                                                     String Qty, String remark) {
        String webMethodName = "op_Commit_Check_Stock_Save_V2";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        AddPropertyInfo(propertyInfos, "Exer_Name", Exer_Name);
        AddPropertyInfo(propertyInfos, "CI_ID", CI_ID);

        AddPropertyInfo(propertyInfos, "X", X);
        AddPropertyInfo(propertyInfos, "Ist_ID", Ist_ID);
        AddPropertyInfo(propertyInfos, "Sub_Ist_ID", Sub_Ist_ID);
        AddPropertyInfo(propertyInfos, "SMT_ID", SMT_ID);
        AddPropertyInfo(propertyInfos, "SMM_ID", SMM_ID);
        AddPropertyInfo(propertyInfos, "SMLI_ID", SMLI_ID);

        AddPropertyInfo(propertyInfos, "Qty", Qty);
        AddPropertyInfo(propertyInfos, "Remark", remark);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;

        return getWS_Result(obj);

    }

    public static WsResult op_Commit_Stock_Result_V4(String Exer_Name, int CI_ID, int Bu_ID, String X,
                                                     Long Ist_ID, Long Sub_Ist_ID, Long SMT_ID, Long SMM_ID, Long SMLI_ID,
                                                     Long LotID, String Qty, String N, String PN, String DQ, String remark) {
        String webMethodName = "op_Commit_Check_Stock_Save_V4";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        AddPropertyInfo(propertyInfos, "Exer_Name", Exer_Name);
        AddPropertyInfo(propertyInfos, "CI_ID", CI_ID);
        AddPropertyInfo(propertyInfos, "Bu_ID", Bu_ID);
        AddPropertyInfo(propertyInfos, "X", X);
        AddPropertyInfo(propertyInfos, "Ist_ID", Ist_ID);
        AddPropertyInfo(propertyInfos, "Sub_Ist_ID", Sub_Ist_ID);
        AddPropertyInfo(propertyInfos, "SMT_ID", SMT_ID);
        AddPropertyInfo(propertyInfos, "SMM_ID", SMM_ID);
        AddPropertyInfo(propertyInfos, "SMLI_ID", SMLI_ID);
        AddPropertyInfo(propertyInfos, "LotID", LotID);
        AddPropertyInfo(propertyInfos, "Qty", Qty);
        AddPropertyInfo(propertyInfos, "N", N);
        AddPropertyInfo(propertyInfos, "PN", PN);
        AddPropertyInfo(propertyInfos, "DQ", DQ);

        AddPropertyInfo(propertyInfos, "Remark", remark);

        System.out.println("==================================Exer_Name = " + Exer_Name + " ci_id  = " + CI_ID + " bu_id  = " + Bu_ID);
        System.out.println("==================================X = " + X + " Ist_ID  = " + Ist_ID + " Sub_Ist_ID  = " + Sub_Ist_ID);
        System.out.println("==================================SMT_ID = " + SMT_ID + " SMM_ID  = " + SMM_ID + " SMLI_ID  = " + SMLI_ID);
        System.out.println("==================================LotID = " + LotID + " Qty  = " + Qty + " N  = " + N);
        System.out.println("==================================PN = " + PN + " DQ  = " + DQ + " Remark  = " + remark);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;

        return getWS_Result(obj);

    }

    //    手工标签，非托盘的盘点
    public static WsResult commit_Product_Manu_Pallet_Not_Pandian_ByBox(String Exer_Name, int CI_ID, int Bu_ID, String X,
                                                                    Long Ist_ID, Long Sub_Ist_ID,  String Qty, String N, String PN, String DQ, String remark, String storeArea, String manuLotNo,int lotID,int psID) {
        String webMethodName = "op_Check_CheckInventory_Product_Manu_Pallet_Not_ByBox";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        AddPropertyInfo(propertyInfos, "Exer_Name", Exer_Name);
        AddPropertyInfo(propertyInfos, "CI_ID", CI_ID);
        AddPropertyInfo(propertyInfos, "Bu_ID", Bu_ID);
        AddPropertyInfo(propertyInfos, "X", X);
        AddPropertyInfo(propertyInfos, "Ist_ID", Ist_ID);
        AddPropertyInfo(propertyInfos, "Sub_Ist_ID", Sub_Ist_ID);

        AddPropertyInfo(propertyInfos, "Qty", Qty);
        AddPropertyInfo(propertyInfos, "N", N);
        AddPropertyInfo(propertyInfos, "PN", PN);
        AddPropertyInfo(propertyInfos, "DQ", DQ);

        AddPropertyInfo(propertyInfos, "Remark", remark);
        AddPropertyInfo(propertyInfos, "storeArea", storeArea);
//        AddPropertyInfo(propertyInfos, "Box_ID", BoxID);
//        AddPropertyInfo(propertyInfos, "Pallet_ID", palletID);
        AddPropertyInfo(propertyInfos, "Lot_ID", lotID);
        AddPropertyInfo(propertyInfos, "PS_ID", psID);
//        AddPropertyInfo(propertyInfos, "manuLotNo", manuLotNo);


        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;

        return getWS_Result(obj);

    }

//    手工标签，托盘的盘点
    public static WsResult commit_Product_Manu_Pallet_Pandian_ByBox(String Exer_Name, int CI_ID, int Bu_ID, String X,
                                                        Long Ist_ID, Long Sub_Ist_ID,  String Qty, String N, String PN, String DQ, String remark, String storeArea, String manuLotNo,int palletID) {
        String webMethodName = "op_Check_CheckInventory_Product_Manu_Pallet_ByBox";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        AddPropertyInfo(propertyInfos, "Exer_Name", Exer_Name);
        AddPropertyInfo(propertyInfos, "CI_ID", CI_ID);
        AddPropertyInfo(propertyInfos, "Bu_ID", Bu_ID);
        AddPropertyInfo(propertyInfos, "X", X);
        AddPropertyInfo(propertyInfos, "Ist_ID", Ist_ID);
        AddPropertyInfo(propertyInfos, "Sub_Ist_ID", Sub_Ist_ID);

        AddPropertyInfo(propertyInfos, "Qty", Qty);
        AddPropertyInfo(propertyInfos, "N", N);
        AddPropertyInfo(propertyInfos, "PN", PN);
        AddPropertyInfo(propertyInfos, "DQ", DQ);

        AddPropertyInfo(propertyInfos, "Remark", remark);
        AddPropertyInfo(propertyInfos, "storeArea", storeArea);
//        AddPropertyInfo(propertyInfos, "Box_ID", BoxID);
        AddPropertyInfo(propertyInfos, "Pallet_ID", palletID);
//        AddPropertyInfo(propertyInfos, "manuLotNo", manuLotNo);

        System.out.println("==================================Exer_Name = " + Exer_Name + " ci_id  = " + CI_ID + " bu_id  = " + Bu_ID);
        System.out.println("==================================X = " + X + " Ist_ID  = " + Ist_ID + " Sub_Ist_ID  = " + Sub_Ist_ID);
        System.out.println("================================== Qty  = " + Qty + " N  = " + N);
        System.out.println("==================================PN = " + PN + " DQ  = " + DQ + " Remark  = " + remark + " ");
        System.out.println("==================================storeArea = " + storeArea + " manuLotNo  = " + manuLotNo + " Pallet_ID  = " + palletID);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;

        return getWS_Result(obj);

    }

    public static WsResult commit_Product_Pandian_ByBox(String Exer_Name, int CI_ID, int Bu_ID, String X,
                                                       Long Ist_ID, Long Sub_Ist_ID,  String Qty, String N, String PN, String DQ, String remark, String storeArea, String manuLotNo,int BoxID) {
        String webMethodName = "op_Check_CheckInventory_Product_ByBox";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        AddPropertyInfo(propertyInfos, "Exer_Name", Exer_Name);
        AddPropertyInfo(propertyInfos, "CI_ID", CI_ID);
        AddPropertyInfo(propertyInfos, "Bu_ID", Bu_ID);
        AddPropertyInfo(propertyInfos, "X", X);
        AddPropertyInfo(propertyInfos, "Ist_ID", Ist_ID);
        AddPropertyInfo(propertyInfos, "Sub_Ist_ID", Sub_Ist_ID);

        AddPropertyInfo(propertyInfos, "Qty", Qty);
        AddPropertyInfo(propertyInfos, "N", N);
        AddPropertyInfo(propertyInfos, "PN", PN);
        AddPropertyInfo(propertyInfos, "DQ", DQ);

        AddPropertyInfo(propertyInfos, "Remark", remark);
        AddPropertyInfo(propertyInfos, "storeArea", storeArea);
        AddPropertyInfo(propertyInfos, "Box_ID", BoxID);
//        AddPropertyInfo(propertyInfos, "manuLotNo", manuLotNo);

        System.out.println("==================================Exer_Name = " + Exer_Name + " ci_id  = " + CI_ID + " bu_id  = " + Bu_ID);
        System.out.println("==================================X = " + X + " Ist_ID  = " + Ist_ID + " Sub_Ist_ID  = " + Sub_Ist_ID);
        System.out.println("================================== Qty  = " + Qty + " N  = " + N);
        System.out.println("==================================PN = " + PN + " DQ  = " + DQ + " Remark  = " + remark + " ");
        System.out.println("==================================storeArea = " + storeArea + " manuLotNo  = " + manuLotNo + " Box_ID  = " + BoxID);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;

        return getWS_Result(obj);

    }

    public static WsResult commit_Self_Product_Pandian(String Exer_Name, int CI_ID, int Bu_ID, String X,
                                                       Long Ist_ID, Long Sub_Ist_ID, int Item_ID, int IV_ID,
                                                       Long LotID, String Qty, String N, String PN, String DQ, String remark, String storeArea, String manuLotNo) {
        String webMethodName = "op_Check_Self_Product_Input_Item";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        AddPropertyInfo(propertyInfos, "Exer_Name", Exer_Name);
        AddPropertyInfo(propertyInfos, "CI_ID", CI_ID);
        AddPropertyInfo(propertyInfos, "Bu_ID", Bu_ID);
        AddPropertyInfo(propertyInfos, "X", X);
        AddPropertyInfo(propertyInfos, "Ist_ID", Ist_ID);
        AddPropertyInfo(propertyInfos, "Sub_Ist_ID", Sub_Ist_ID);
//        AddPropertyInfo(propertyInfos, "SMT_ID", SMT_ID);
//        AddPropertyInfo(propertyInfos, "SMM_ID", SMM_ID);
//        AddPropertyInfo(propertyInfos, "SMLI_ID", SMLI_ID);
        AddPropertyInfo(propertyInfos, "Item_ID", Item_ID);
        AddPropertyInfo(propertyInfos, "IV_ID", IV_ID);
        AddPropertyInfo(propertyInfos, "LotID", LotID);
        AddPropertyInfo(propertyInfos, "Qty", Qty);
        AddPropertyInfo(propertyInfos, "N", N);
        AddPropertyInfo(propertyInfos, "PN", PN);
        AddPropertyInfo(propertyInfos, "DQ", DQ);

        AddPropertyInfo(propertyInfos, "Remark", remark);
        AddPropertyInfo(propertyInfos, "storeArea", storeArea);
        AddPropertyInfo(propertyInfos, "manuLotNo", manuLotNo);

        System.out.println("==================================Exer_Name = " + Exer_Name + " ci_id  = " + CI_ID + " bu_id  = " + Bu_ID);
        System.out.println("==================================X = " + X + " Ist_ID  = " + Ist_ID + " Sub_Ist_ID  = " + Sub_Ist_ID);
        System.out.println("==================================Item_ID = " + Item_ID + " IV_ID  = " + IV_ID);
        System.out.println("==================================LotID = " + LotID + " Qty  = " + Qty + " N  = " + N);
        System.out.println("==================================PN = " + PN + " DQ  = " + DQ + " Remark  = " + remark + " ");
        System.out.println("==================================storeArea = " + storeArea + " manuLotNo  = " + manuLotNo);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;

        return getWS_Result(obj);

    }


    public static WsResult op_CheckInventory_Item_Wujin(String Exer_Name, int CI_ID, int Bu_ID, String X,
                                                        Long Ist_ID, Long Sub_Ist_ID, long Item_ID, long IV_ID,
                                                        Long LotID, String Qty, String N, String PN, String DQ, String remark, String storeArea, String manuLotNo) {
        String webMethodName = "op_CheckInventory_Item_Wujin";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        AddPropertyInfo(propertyInfos, "Exer_Name", Exer_Name);
        AddPropertyInfo(propertyInfos, "CI_ID", CI_ID);
        AddPropertyInfo(propertyInfos, "Bu_ID", Bu_ID);
        AddPropertyInfo(propertyInfos, "X", X);
        AddPropertyInfo(propertyInfos, "Ist_ID", Ist_ID);
        AddPropertyInfo(propertyInfos, "Sub_Ist_ID", Sub_Ist_ID);
//        AddPropertyInfo(propertyInfos, "SMT_ID", SMT_ID);
//        AddPropertyInfo(propertyInfos, "SMM_ID", SMM_ID);
//        AddPropertyInfo(propertyInfos, "SMLI_ID", SMLI_ID);
        AddPropertyInfo(propertyInfos, "Item_ID", Item_ID);
        AddPropertyInfo(propertyInfos, "IV_ID", IV_ID);
//        AddPropertyInfo(propertyInfos, "LotID", LotID);
        AddPropertyInfo(propertyInfos, "Qty", Qty);
        AddPropertyInfo(propertyInfos, "N", N);
        AddPropertyInfo(propertyInfos, "PN", PN);
        AddPropertyInfo(propertyInfos, "DQ", DQ);

        AddPropertyInfo(propertyInfos, "Remark", remark);
        AddPropertyInfo(propertyInfos, "storeArea", storeArea);
        AddPropertyInfo(propertyInfos, "manuLotNo", manuLotNo);

        System.out.println("==================================Exer_Name = " + Exer_Name + " ci_id  = " + CI_ID + " bu_id  = " + Bu_ID);
        System.out.println("==================================X = " + X + " Ist_ID  = " + Ist_ID + " Sub_Ist_ID  = " + Sub_Ist_ID);
        System.out.println("==================================Item_ID = " + Item_ID + " IV_ID  = " + IV_ID);
        System.out.println("==================================LotID = " + LotID + " Qty  = " + Qty + " N  = " + N);
        System.out.println("==================================PN = " + PN + " DQ  = " + DQ + " Remark  = " + remark + " ");
        System.out.println("==================================storeArea = " + storeArea + " manuLotNo  = " + manuLotNo);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;

        return getWS_Result(obj);

    }

    /**
     * 盘点范围先定：列出待扫描草稿作业。
     * 2026-10-24 john
     */
    public static WsResult op_CheckInventory_ScopeListV2(int Bu_ID, int Warehouse_ID, int Ac_Type,
                                                          String UserName, String Password) {
        String webMethodName = "op_CheckInventory_ScopeListV2_New";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        AddPropertyInfo(propertyInfos, "Bu_ID", Bu_ID);
        AddPropertyInfo(propertyInfos, "Warehouse_ID", Warehouse_ID);
        AddPropertyInfo(propertyInfos, "Ac_Type", Ac_Type);
        AddPropertyInfo(propertyInfos, "HR_ID", UserSingleton.get().getHRID());
//        AddPropertyInfo(propertyInfos, "UserName", UserName);
//        AddPropertyInfo(propertyInfos, "Password", Password);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;
        WsResult result = getWS_Result(obj);
        System.out.println("### InventoryScope RETURN " + webMethodName + " Result=" + result.getResult());
        System.out.println("### InventoryScope Info " + result.getInfo());
        System.out.println("### InventoryScope ErrorInfo " + result.getErrorInfo());
        return result;
    }

    /**
     * 盘点范围先定：查看已扫描/冻结范围。
     * 2026-10-24 john
     */
    public static WsResult op_CheckInventory_ScopeLocationsV2(int CountSession_ID, int Bu_ID, int Warehouse_ID,
                                                              int Ac_Type, String UserName, String Password) {
        String webMethodName = "op_CheckInventory_ScopeLocationsV2_New";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        AddPropertyInfo(propertyInfos, "CountSession_ID", CountSession_ID);
        AddPropertyInfo(propertyInfos, "Bu_ID", Bu_ID);
        AddPropertyInfo(propertyInfos, "Warehouse_ID", Warehouse_ID);
        AddPropertyInfo(propertyInfos, "Ac_Type", Ac_Type);
        AddPropertyInfo(propertyInfos, "HR_ID", UserSingleton.get().getHRID());
//        AddPropertyInfo(propertyInfos, "UserName", UserName);
//        AddPropertyInfo(propertyInfos, "Password", Password);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;
        WsResult result = getWS_Result(obj);
        System.out.println("### InventoryScope RETURN " + webMethodName + " Result=" + result.getResult());
        System.out.println("### InventoryScope Info " + result.getInfo());
        System.out.println("### InventoryScope ErrorInfo " + result.getErrorInfo());
        return result;
    }

    /**
     * 盘点范围先定：扫描区域或子库位条码并加入草稿范围。
     * 2026-10-24 john
     */
    public static WsResult op_CheckInventory_ScopeScanV2(String X, int CountSession_ID, int Bu_ID,
                                                         int Warehouse_ID, int Ac_Type,
                                                         String UserName, String Password) {
        String webMethodName = "op_CheckInventory_ScopeScanV2_New";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        AddPropertyInfo(propertyInfos, "X", X);
        AddPropertyInfo(propertyInfos, "CountSession_ID", CountSession_ID);
        AddPropertyInfo(propertyInfos, "Bu_ID", Bu_ID);
        AddPropertyInfo(propertyInfos, "Warehouse_ID", Warehouse_ID);
        AddPropertyInfo(propertyInfos, "Ac_Type", Ac_Type);
        AddPropertyInfo(propertyInfos, "HR_ID", UserSingleton.get().getHRID());
//        AddPropertyInfo(propertyInfos, "UserName", UserName);
//        AddPropertyInfo(propertyInfos, "Password", Password);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;
        WsResult result = getWS_Result(obj);
        System.out.println("### InventoryScope RETURN " + webMethodName + " Result=" + result.getResult());
        System.out.println("### InventoryScope Info " + result.getInfo());
        System.out.println("### InventoryScope ErrorInfo " + result.getErrorInfo());
        return result;
    }

    /**
     * 2026-10-29 john 新盘点 V3 _New 统一调用：QueryJson + HR_ID。
     * 不信任 JSON 内身份字段，HR_ID 由当前登录人员提供。
     */
    private static WsResult callCheckInventoryV3(String webMethodName, String queryJson) {
        System.out.println("### InventoryV3 CALL " + webMethodName);
        System.out.println("### InventoryV3 QueryJson " + queryJson);
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        AddPropertyInfo(propertyInfos, "QueryJson", queryJson);
        AddPropertyInfo(propertyInfos, "HR_ID", UserSingleton.get().getHRID());

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        if (envelope == null || envelope.bodyIn == null) {
            WsResult fail = new WsResult();
            fail.setResult(false);
            fail.setErrorInfo("网络请求失败");
            System.out.println("### InventoryV3 RETURN " + webMethodName + " Result=false ErrorInfo=网络请求失败");
            return fail;
        }
        if (envelope.bodyIn instanceof SoapFault) {
            WsResult fail = new WsResult();
            fail.setResult(false);
            fail.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
            System.out.println("### InventoryV3 RETURN " + webMethodName + " SoapFault=" + fail.getErrorInfo());
            return fail;
        }
        WsResult result = Get_WS_Result((SoapObject) envelope.bodyIn);
        System.out.println("### InventoryV3 RETURN " + webMethodName + " Result=" + result.getResult());
        System.out.println("### InventoryV3 ErrorInfo " + result.getErrorInfo());
        System.out.println("### InventoryV3 Info " + result.getInfo());
        return result;
    }

    public static WsResult op_CheckInventory_JobQueryV3_New(String queryJson) {
        return callCheckInventoryV3("op_CheckInventory_JobQueryV3_New", queryJson);
    }

    public static WsResult op_CheckInventory_JobActionV3_New(String queryJson) {
        return callCheckInventoryV3("op_CheckInventory_JobActionV3_New", queryJson);
    }

    public static WsResult op_CheckInventory_ListV3_New(String queryJson) {
        return callCheckInventoryV3("op_CheckInventory_ListV3_New", queryJson);
    }

    public static WsResult op_CheckInventory_TaskLabelResolveV3_New(String queryJson) {
        return callCheckInventoryV3("op_CheckInventory_TaskLabelResolveV3_New", queryJson);
    }

    public static WsResult op_CheckInventory_BindTaskV3_New(String queryJson) {
        return callCheckInventoryV3("op_CheckInventory_BindTaskV3_New", queryJson);
    }

    public static WsResult op_CheckInventory_ScanLocationV3_New(String queryJson) {
        return callCheckInventoryV3("op_CheckInventory_ScanLocationV3_New", queryJson);
    }

    public static WsResult op_CheckInventory_LocationResultV3_New(String queryJson) {
        return callCheckInventoryV3("op_CheckInventory_LocationResultV3_New", queryJson);
    }

    public static WsResult op_CheckInventory_ResolveItemV3_New(String queryJson) {
        return callCheckInventoryV3("op_CheckInventory_ResolveItemV3_New", queryJson);
    }

    public static WsResult op_CheckInventory_ItemSearchV3_New(String queryJson) {
        return callCheckInventoryV3("op_CheckInventory_ItemSearchV3_New", queryJson);
    }

    public static WsResult op_CheckInventory_SaveV3_New(String queryJson) {
        return callCheckInventoryV3("op_CheckInventory_SaveV3_New", queryJson);
    }

    public static WsResult op_CheckInventory_CompleteV3_New(String queryJson) {
        return callCheckInventoryV3("op_CheckInventory_CompleteV3_New", queryJson);
    }

    public static WsResult op_CheckInventory_CorrectV3_New(String queryJson) {
        return callCheckInventoryV3("op_CheckInventory_CorrectV3_New", queryJson);
    }

    public static WsResult op_CheckInventory_VoidV3_New(String queryJson) {
        return callCheckInventoryV3("op_CheckInventory_VoidV3_New", queryJson);
    }

    /**
     * codex by john 2026-11-28 - 成品仓 V3 选择仓库
     */
    public static WsResult op_CheckInventory_ProductWarehousesV3_New(String queryJson) {
        return callCheckInventoryV3("op_CheckInventory_ProductWarehousesV3_New", queryJson);
    }

    /**
     * codex by john 2026-12-23 - 杭州无纸化盘点“我的任务”。
     * 服务端按当前 HR_ID 及有效代理关系返回任务，客户端只传查询参数。
     */
    public static WsResult op_Hangzhou_Stocktake_MyTasks(String queryJson) {
        return callCheckInventoryV3("op_Hangzhou_Stocktake_MyTasks", queryJson);
    }

    /**
     * codex by john 2026-11-28 - 计划管理登录字段加密，结果只放在本次进程内存。
     */
    public static String encryptPlanLoginValue(String value) {
        if (TextUtils.isEmpty(value)) {
            return "";
        }
        try {
            return EncryptDecryptUtil.encryptToBase64(value, key);
        } catch (Exception e) {
            return "";
        }
    }

    /**
     * codex by john 2026-11-28 - 新版计划管理查询。
     */
    public static WsResult opAndroidPlanManageQuery(
            String encryptedHrName, String encryptedPw, String queryJson) {
        return callAndroidPlanManage("op_Android_PlanManage_Query",
                encryptedHrName, encryptedPw, queryJson);
    }

    public static WsResult opAndroidStockPutLineIssueSummary(
            String encryptedName, String encryptedPassword, String queryJson) {
        return callAndroidPlanManage("op_Android_StockPut_LineIssueSummary",
                encryptedName, encryptedPassword, queryJson);
    }

    /**
     * codex by john 2026-11-28 - 新版计划管理动作，当前仅保存本人备注。
     */
    public static WsResult opAndroidPlanManageAction(
            String encryptedHrName, String encryptedPw, String queryJson) {
        return callAndroidPlanManage("op_Android_PlanManage_Action",
                encryptedHrName, encryptedPw, queryJson);
    }

    // 杭州派发试点只读取本人待办和校验区域，不提交盘点数量。
    public static WsResult callHangzhouStocktake(String action, String token, String queryJson) {
        return callProtectedStocktake("op_Android_Hangzhou_Stocktake", "杭州盘点", action, token, queryJson);
    }

    public static WsResult callFinanceStocktake(android.content.Context context, String action, String token, String queryJson) {
        WsResult failure = new WsResult();
        failure.setResult(false);
        if (android.os.Build.VERSION.SDK_INT < 21) {
            failure.setErrorInfo("财务安全接口需要 Android 5.0 或更新版本。");
            return failure;
        }
        final String method = "op_Android_InventoryCountFinanceSecure";
        try {
            FinanceSoapEnvelope protection = new FinanceSoapEnvelope();
            ArrayList<PropertyInfo> properties = new ArrayList<>();
            AddPropertyInfo(properties, "Packet", protection.seal(context, action, token, queryJson));
            SoapSerializationEnvelope envelope = invokeSupplierWS(properties, method, 12000);
            if (envelope.bodyIn == null) {
                failure.setErrorInfo("手机当前所连站点未返回财务 SOAP 响应，请检查网络与站点部署");
                return failure;
            }
            if (envelope.bodyIn instanceof SoapFault) {
                failure.setErrorInfo("财务 SOAP 接口未就绪，请核对手机所连站点是否已发布新版接口。");
                return failure;
            }
            WsResult wrapper = parseWebAnswer(envelope);
            if (wrapper.getResult()) {
                return protection.open(wrapper.getInfo());
            }
            // 外层不是认证业务回执；只映射约定的诊断码，不采信任意外层文本。
            String code = wrapper.getErrorInfo();
            if ("FIN_SOAP_CERT".equals(code)) {
                failure.setErrorInfo("财务 SOAP 服务器未配置可用证书或 IIS 无权读取私钥");
            } else if ("FIN_SOAP_NONCE_STORE".equals(code)) {
                failure.setErrorInfo("财务 SOAP 防重放表未部署，或服务账号没有访问权限");
            } else if ("FIN_SOAP_CLOCK".equals(code)) {
                failure.setErrorInfo("手机时间与服务器不一致，请打开自动日期和时间");
            } else if ("FIN_SOAP_REPEAT".equals(code)) {
                failure.setErrorInfo("财务 SOAP 请求已处理，请重新发起");
            } else {
                failure.setErrorInfo("财务安全 SOAP 未返回有效回执，请核对手机所连站点和证书配置");
            }
        } catch (Exception e) {
            failure.setErrorInfo("财务安全 SOAP 连接或回执验证失败，请检查网络后重试。");
        }
        return failure;
    }

    public static WsResult openFinanceStocktakeSession(android.content.Context context, String name, String password) {
        try {
            org.json.JSONObject query = new org.json.JSONObject();
            query.put("HR_Name", encryptPlanLoginValue(name));
            query.put("PW", encryptPlanLoginValue(password));
            return callFinanceStocktake(context, "LoginSession", "", query.toString());
        } catch (org.json.JSONException ignored) {
            WsResult failure = new WsResult();
            failure.setResult(false);
            failure.setErrorInfo("无法准备财务抽盘登录信息");
            return failure;
        }
    }

    // 样件调拨只走现有 SOAP 连接，两个方法分别处理出库和待收单入库。
    public static WsResult callSampleTransferSingle(boolean receipt, String action, String token, String queryJson) {
        String method = receipt ? "op_Android_SampleTransfer_In_Single" : "op_Android_SampleTransfer_Out_Single";
        ArrayList<PropertyInfo> properties = new ArrayList<>();
        AddPropertyInfo(properties, "Action", action);
        AddPropertyInfo(properties, "SessionToken", safeValue(token));
        AddPropertyInfo(properties, "QueryJson", queryJson);
        SoapSerializationEnvelope envelope = invokeSupplierWS(properties, method);
        if (envelope != null && envelope.bodyIn instanceof SoapObject) {
            return parseWebAnswer(envelope);
        }
        WsResult failure = new WsResult();
        failure.setResult(false);
        failure.setErrorInfo("样件调拨服务无有效回执，请确认单据状态后再操作。");
        return failure;
    }

    private static WsResult callProtectedStocktake(String method, String feature, String action,
                                                   String token, String queryJson) {
        SoapObject body = new SoapObject(NAMESPACE, method);
        body.addProperty("Action", action);
        body.addProperty("SessionToken", safeValue(token));
        body.addProperty("QueryJson", queryJson);
        SoapSerializationEnvelope envelope = new SoapSerializationEnvelope(SoapEnvelope.VER11);
        envelope.dotNet = true;
        envelope.setOutputSoapObject(body);

        UserSingleton user = UserSingleton.get();
        boolean intranet = user.isCurrentInnerNetLink() || TextUtils.equals(Current_Net_Link, "Intranet");
        boolean test = user.isTestEnvironment();
        String endpoint;
        if (intranet) {
            endpoint = test ? URL_Intranet_Test : URL_Intranet;
        } else {
            // 外网只试同一WMS主机的HTTPS，不把密码或票据降级发到8188的明文入口。
            String path = test ? "/Test_Wss_Test_Environment/Service.svc" : "/Test_Wss/Service.svc";
            endpoint = "https://" + android.net.Uri.parse(IP).getHost() + path;
        }
        HttpTransportSE transport = new HttpTransportSE(endpoint, 5000);
        transport.debug = false;
        try {
            transport.call(SOAP_ACTION + method, envelope);
            if (envelope.bodyIn instanceof SoapObject) {
                return parseWebAnswer(envelope);
            }
        } catch (Exception ignored) {
            // 不将SOAP异常正文和登录请求写入日志；普通登录不受杭州服务故障影响。
        }
        WsResult failure = new WsResult();
        failure.setResult(false);
        failure.setErrorInfo(intranet ? feature + "服务未响应，请确认当前站点已发布新版接口"
                : "无法连接" + feature + "外网 HTTPS 服务，请联系信息部确认站点配置");
        return failure;
    }

    public static WsResult openHangzhouStocktakeSession(String name, String password) {
        org.json.JSONObject query = new org.json.JSONObject();
        try {
            query.put("HR_Name", encryptPlanLoginValue(name));
            query.put("PW", encryptPlanLoginValue(password));
            return callHangzhouStocktake("LoginSession", "", query.toString());
        } catch (org.json.JSONException ignored) {
            WsResult failure = new WsResult();
            failure.setResult(false);
            failure.setErrorInfo("无法准备杭州盘点登录信息");
            return failure;
        }
    }

    // 保留旧版SOAP客户端包装，杭州工作台改用上面的统一契约。
    public static WsResult queryHangzhouStocktakeTasks(String name, String password, String query) {
        return callAndroidPlanManage("op_Hangzhou_Stocktake_MyTasks", name, password, query);
    }

    public static WsResult verifyHangzhouStocktakeLocation(String name, String password, String query) {
        return callAndroidPlanManage("op_Hangzhou_Stocktake_ResolveContext", name, password, query);
    }

    private static WsResult callAndroidPlanManage(
            String webMethodName, String encryptedHrName,
            String encryptedPw, String queryJson) {
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        AddPropertyInfo(propertyInfos, "HR_Name", safeValue(encryptedHrName));
        AddPropertyInfo(propertyInfos, "PW", safeValue(encryptedPw));
        AddPropertyInfo(propertyInfos, "QueryJson", safeValue(queryJson));
        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        return parseWebAnswer(envelope);
    }

    public static WsResult op_Commit_Stock_Result_V3(String Exer_Name, int CI_ID, String X,
                                                     Long Ist_ID, Long Sub_Ist_ID, Long SMT_ID, Long SMM_ID, Long SMLI_ID,
                                                     String Qty, String N, String PN, String DQ, String remark) {
        String webMethodName = "op_Commit_Check_Stock_Save_V3";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        AddPropertyInfo(propertyInfos, "Exer_Name", Exer_Name);
        AddPropertyInfo(propertyInfos, "CI_ID", CI_ID);

        AddPropertyInfo(propertyInfos, "X", X);
        AddPropertyInfo(propertyInfos, "Ist_ID", Ist_ID);
        AddPropertyInfo(propertyInfos, "Sub_Ist_ID", Sub_Ist_ID);
        AddPropertyInfo(propertyInfos, "SMT_ID", SMT_ID);
        AddPropertyInfo(propertyInfos, "SMM_ID", SMM_ID);
        AddPropertyInfo(propertyInfos, "SMLI_ID", SMLI_ID);

        AddPropertyInfo(propertyInfos, "Qty", Qty);
        AddPropertyInfo(propertyInfos, "N", N);
        AddPropertyInfo(propertyInfos, "PN", PN);
        AddPropertyInfo(propertyInfos, "DQ", DQ);

        AddPropertyInfo(propertyInfos, "Remark", remark);
        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;
        return getWS_Result(obj);

    }

    public static BoxItemEntity op_Check_Commit_Freeze_Item_Barcode(String X) {
        String webMethodName = "op_Check_Commit_Inv_Barcode";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        AddPropertyInfo(propertyInfos, "X", X);
        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;

        BoxItemEntity box_item = new BoxItemEntity();

        if (obj != null) {
            int count = obj.getPropertyCount();
            SoapObject obj2;
            for (int i = 0; i < count; i++) {
                obj2 = (SoapObject) obj.getProperty(i);

                box_item.setResult(Boolean.parseBoolean(obj2.getProperty("Result").toString()));

                if (!box_item.getResult()) {
                    box_item.setErrorInfo(obj2.getProperty("ErrorInfo").toString());
                } else {
                    fill_box_item(box_item, obj2);

                    /*
                    box_item.setDIII_ID(Long.parseLong(obj2.getProperty("DIII_ID").toString()));
                    box_item.setSMT_ID(Long.parseLong(obj2.getProperty("SMT_ID").toString()));
                    box_item.setSMM_ID(Long.parseLong(obj2.getProperty("SMM_ID").toString()));
                    box_item.setSMLI_ID(Long.parseLong(obj2.getProperty("SMLI_ID").toString()));
                    box_item.setItem_ID(Long.parseLong(obj2.getProperty("Item_ID").toString()));
                    box_item.setIV_ID(Long.parseLong(obj2.getProperty("IV_ID").toString()));
                    box_item.setItemName(obj2.getProperty("ItemName").toString());
                    box_item.setQty(Float.parseFloat(obj2.getProperty("Qty").toString()));
                    box_item.setIstName(obj2.getProperty("IstName").toString());
                    box_item.setFreezeStatus(obj2.getProperty("FreezeStatus").toString());
                    */
                }

            }

        }

        return box_item;
    }

    public static WsResult op_Commit_Move_Item(BoxItemEntity box_item) {
        String webMethodName = "op_Commit_Inv_Move";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        AddPropertyInfo(propertyInfos, "Bu_ID", UserSingleton.get().getUserInfo().getBu_ID());
        AddPropertyInfo(propertyInfos, "SenderID", UserSingleton.get().getHRID());
        AddPropertyInfo(propertyInfos, "SMLI_ID", box_item.getSMLI_ID());
        AddPropertyInfo(propertyInfos, "SMM_ID", box_item.getSMM_ID());
        AddPropertyInfo(propertyInfos, "SMT_ID", box_item.getSMT_ID());
        AddPropertyInfo(propertyInfos, "Ist_ID", box_item.getIst_ID());
        AddPropertyInfo(propertyInfos, "Sub_Ist_ID", box_item.getSub_Ist_ID());

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);

        SoapObject obj = (SoapObject) envelope.bodyIn;

        WsResult result = Get_WS_Result(obj);


        return result;

    }

    //2026-06-09 john 这里是处理备料系统中撤回备料的操作，与普通的移库操作作区别
//    public static WsResult op_Commit_Inv_Move_BackUp_Cancel(BoxItemEntity box_item) {
//        String webMethodName = "op_Commit_Inv_Move_BackUp_Cancel";
//        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
//
//        AddPropertyInfo(propertyInfos, "Bu_ID", UserSingleton.get().getUserInfo().getBu_ID());
//        AddPropertyInfo(propertyInfos, "SenderID", UserSingleton.get().getHRID());
//        AddPropertyInfo(propertyInfos, "SMLI_ID", box_item.getSMLI_ID());
//        AddPropertyInfo(propertyInfos, "SMM_ID", box_item.getSMM_ID());
//        AddPropertyInfo(propertyInfos, "SMT_ID", box_item.getSMT_ID());
//        AddPropertyInfo(propertyInfos, "Ist_ID", box_item.getIst_ID());
//        AddPropertyInfo(propertyInfos, "Sub_Ist_ID", box_item.getSub_Ist_ID());
//
//        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
//
//        SoapObject obj = (SoapObject) envelope.bodyIn;
//
//        WsResult result = Get_WS_Result(obj);
//
//
//        return result;
//
//    }

    //2026-06-25 john 这里是处理备料系统中撤回备料的操作，与普通的移库操作作区别,并处理移库后位置
//    2026-06-29 john 加上mpiwc_id
    public static WsResult op_Commit_Inv_Move_BackUp_Cancel(long MPIWC_ID,BoxItemEntity box_item,long istID,long subISTID) {
        String webMethodName = "op_Commit_Inv_Move_BackUp_Cancel";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        AddPropertyInfo(propertyInfos, "MPIWC_ID", MPIWC_ID);
        AddPropertyInfo(propertyInfos, "Bu_ID", UserSingleton.get().getUserInfo().getBu_ID());
        AddPropertyInfo(propertyInfos, "SenderID", UserSingleton.get().getHRID());
        AddPropertyInfo(propertyInfos, "SMLI_ID", box_item.getSMLI_ID());
        AddPropertyInfo(propertyInfos, "SMM_ID", box_item.getSMM_ID());
        AddPropertyInfo(propertyInfos, "SMT_ID", box_item.getSMT_ID());
        AddPropertyInfo(propertyInfos, "Ist_ID", istID);
        AddPropertyInfo(propertyInfos, "Sub_Ist_ID", subISTID);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);

        SoapObject obj = (SoapObject) envelope.bodyIn;

        WsResult result = Get_WS_Result(obj);


        return result;

    }

    public static WsResult op_Commit_Freeze_Inv(BoxItemEntity box_item,String remark,int buID) {
//        String webMethodName = "op_Commit_Freeze_Inv";
//        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
//
////        AddPropertyInfo(propertyInfos, "SenderID", UserInfoEntity.ID);
//        AddPropertyInfo(propertyInfos, "SenderID", UserSingleton.get().getHRID());
//        AddPropertyInfo(propertyInfos, "SMLI_ID", box_item.getSMLI_ID());
//        AddPropertyInfo(propertyInfos, "SMT_ID", box_item.getSMT_ID());
//
//        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
//
//        SoapObject obj = (SoapObject) envelope.bodyIn;
//
//        WsResult result = Get_WS_Result(obj);
//
//
//        return result;
        return op_Commit_Freeze_Inv(box_item.getSMLI_ID(), box_item.getSMT_ID(),remark,buID);

    }

    //// TODO: 11/19/24 增加、remark，bu_id
    public static WsResult op_Commit_Freeze_Inv(long smli_id, long smt_id,String remark,int buID) {
        String webMethodName = "op_Commit_Freeze_Inv";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

//        AddPropertyInfo(propertyInfos, "SenderID", UserInfoEntity.ID);
        AddPropertyInfo(propertyInfos, "SenderID", UserSingleton.get().getHRID());
        AddPropertyInfo(propertyInfos, "SMLI_ID", smli_id);
        AddPropertyInfo(propertyInfos, "SMT_ID", smt_id);
        AddPropertyInfo(propertyInfos, "Remark", remark);
        AddPropertyInfo(propertyInfos, "Bu_ID", buID);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);

        SoapObject obj = (SoapObject) envelope.bodyIn;

        WsResult result = Get_WS_Result(obj);


        return result;

    }

    public static WsResult op_Get_Freeze_Remark(int lotid) {
        String webMethodName = "get_Part_Freeze_Remark";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        AddPropertyInfo(propertyInfos, "Bu_ID", UserSingleton.get().getUserInfo() .getBu_ID());
        AddPropertyInfo(propertyInfos, "Item_ID", UserSingleton.get().getItemID() );
        AddPropertyInfo(propertyInfos, "LotID", lotid );

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);

        SoapObject obj = (SoapObject) envelope.bodyIn;

        WsResult result = Get_WS_Result(obj);


        return result;
    }


    public static WsResult op_Get_MW_Assist_Items(int Bu_ID, long PItem_ID) {
        String webMethodName = "op_Get_MW_Assist_Items";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        AddPropertyInfo(propertyInfos, "Bu_ID", Bu_ID);
        AddPropertyInfo(propertyInfos, "PItem_ID", PItem_ID);

        System.out.println("### op_Get_MW_Assist_Items Bu_ID=" + Bu_ID + " PItem_ID=" + PItem_ID);
        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        if (envelope == null || envelope.bodyIn == null) {
            WsResult fail = new WsResult();
            fail.setResult(false);
            fail.setErrorInfo("网络请求失败");
            return fail;
        }
        if (envelope.bodyIn instanceof SoapFault) {
            WsResult fail = new WsResult();
            fail.setResult(false);
            fail.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
            return fail;
        }
        WsResult result = Get_WS_Result((SoapObject) envelope.bodyIn);
        System.out.println("### op_Get_MW_Assist_Items Result=" + result.getResult());
        System.out.println("### op_Get_MW_Assist_Items ErrorInfo=" + result.getErrorInfo());
        System.out.println("### op_Get_MW_Assist_Items Info=" + result.getInfo());
        return result;
    }

    public static WsResult op_Commit_Freeze_Inv_By_Lot_Mobile(long lotid) {
        String webMethodName = "op_Commit_Freeze_Inv_By_Lot_Mobile";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        System.out.println("========================= lotid = " + lotid);

//        AddPropertyInfo(propertyInfos, "SenderID", UserInfoEntity.ID);
        AddPropertyInfo(propertyInfos, "SenderID", UserSingleton.get().getHRID());
        AddPropertyInfo(propertyInfos, "LotId", lotid + "");

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);

        SoapObject obj = (SoapObject) envelope.bodyIn;

        WsResult result = Get_WS_Result(obj);


        return result;
    }

    public static WsResult op_Commit_FreezeNot_Inv(BoxItemEntity box_item,String remark,int buID ) {
//        String webMethodName = "op_Commit_FreezeNot_Inv";
//        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
//
////        AddPropertyInfo(propertyInfos, "SenderID", UserInfoEntity.ID);
//        AddPropertyInfo(propertyInfos, "SenderID", UserSingleton.get().getHRID());
//        AddPropertyInfo(propertyInfos, "SMLI_ID", box_item.getSMLI_ID());
//        AddPropertyInfo(propertyInfos, "SMT_ID", box_item.getSMT_ID());
//
//        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
//
//        SoapObject obj = (SoapObject) envelope.bodyIn;
//
//        WsResult result = Get_WS_Result(obj);
//
//        return result;
        return op_Commit_FreezeNot_Inv(box_item.getSMLI_ID(), box_item.getSMT_ID(),remark,buID);

    }


    public static WsResult op_Commit_FreezeNot_Inv(long smli_id, long smt_id,String remark,int buID ) {
        String webMethodName = "op_Commit_FreezeNot_Inv";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

//        AddPropertyInfo(propertyInfos, "SenderID", UserInfoEntity.ID);
        AddPropertyInfo(propertyInfos, "SenderID", UserSingleton.get().getHRID());
        AddPropertyInfo(propertyInfos, "SMLI_ID", smli_id);
        AddPropertyInfo(propertyInfos, "SMT_ID", smt_id);
        //// TODO: 11/19/24 增加两字段
        AddPropertyInfo(propertyInfos, "Remark", remark);
        AddPropertyInfo(propertyInfos, "Bu_ID", buID);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);

        SoapObject obj = (SoapObject) envelope.bodyIn;

        WsResult result = Get_WS_Result(obj);

        return result;

    }

    public static WsResult op_Commit_FreezeNot_Inv_By_Lot_Mobile(long lotid) {
        String webMethodName = "op_Commit_FreezeNot_Inv_By_Lot_Mobile";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

//        AddPropertyInfo(propertyInfos, "SenderID", UserInfoEntity.ID);
        AddPropertyInfo(propertyInfos, "SenderID", UserSingleton.get().getHRID());
//        AddPropertyInfo(propertyInfos, "LotID", lotid);
        //Long型的webservice交互常有问题
        AddPropertyInfo(propertyInfos, "LotId", lotid);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);

        SoapObject obj = (SoapObject) envelope.bodyIn;

        WsResult result = Get_WS_Result(obj);

        return result;

    }

    public static WsResult getWS_Result(SoapObject obj) {
        return Get_WS_Result(obj);
    }

    //todo
    public static WsResult Get_WS_Result(SoapObject obj) {

        WsResult result = new WsResult();

        if (obj != null) {
            int count = obj.getPropertyCount();
            SoapObject obj2;

            for (int i = 0; i < count; i++) {
                obj2 = (SoapObject) obj.getProperty(i);
                if (obj2.getProperty("Result") != null) {
                    result.setResult(Boolean.parseBoolean(obj2.getProperty("Result").toString()));
                }

                if (obj2.getProperty("Info") != null) {
                    result.setInfo(obj2.getProperty("Info").toString());
                    if (result.getErrorInfo() == null || result.getErrorInfo().length() == 0) {
                        result.setErrorInfo(obj2.getProperty("Info").toString());
                    }
                }

                if (obj2.getProperty("ErrorInfo") != null) {
                    result.setErrorInfo(obj2.getProperty("ErrorInfo").toString());
                }
                if (obj2.getProperty("ID") != null) {
                    result.setID(Long.parseLong(obj2.getProperty("ID").toString()));
                }
            }
        }
        return result;
    }

    public static WsResult getDataTable(String sql) {
        System.out.println("================ getDataTable sql =" + sql);
        int maxCount = 1000;
        //方便打印完整log
        if (sql.length() > maxCount) {
            for (int i = 0; i < sql.length(); i += maxCount) {
                if (i + maxCount < sql.length()) {
                    Log.i("resCounter" + i, sql.substring(i, i + maxCount));
//                   System.out.println("resCounter" + i + sql.substring(i, i + maxCount));
                } else {
                    Log.i("resCounter" + i, sql.substring(i, sql.length()));
//                    System.out.println("resCounter" + i + sql.substring(i, sql.length()));
                }
            }
        } else {
//            Log.i("resinfo", sql);
            Log.i("resCounter", sql);
        }
//        System.out.println(String.format("********* %s", sql));
        WsResult result = null;
        String webMethodName = "GetAndroidData";
        ArrayList<PropertyInfo> propertyInfoList = new ArrayList<>();
        String crpSql = "";
        try {
            crpSql = EncryptDecryptUtil.encryptToBase64(sql, key);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }

        AddPropertyInfo(propertyInfoList, "CryptSQL", crpSql);
        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfoList, webMethodName);
        if (envelope == null || envelope.bodyIn == null) {
            WsResult fail = new WsResult();
            fail.setResult(false);
            fail.setErrorInfo("网络请求失败");
            return fail;
        }
        if (envelope.bodyIn instanceof SoapFault) {
            WsResult fail = new WsResult();
            fail.setResult(false);
            fail.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
            return fail;
        }
        SoapObject obj = (SoapObject) envelope.bodyIn;
        result = getWS_Result(obj);
        if (result == null) {
            result = new WsResult();
            result.setResult(false);
            result.setErrorInfo("查询接口无返回结果");
        }
        System.out.println("================ json =" + result.getErrorInfo());
        return result;
    }

//    public static boolean insertDeliveryOrder_Item(SDZHSinglePartBean model) {
//
//        String sql = "INSERT INTO DeliveryOrder_Item (BoxCode, DOI_NO, CustomerProductNo,DOI_Code, WorkNo, ProductId, LineId, IsDelete) VALUES('" + model.BoxCode + "','" + model.DOI_NO + "','" + model.CustomerProductNo + "','" + model.DOI_Code + "','" + model.WorkNo + "'," + model.ProductId.ToString() + "," + model.LineId.ToString() + ",0)";
//        return DC.ExecuteNonQuery(sql);
//    }
//
//
//    public static boolean updateDeliveryOrder_Box(String columns, String where) {
//
//        String sql = " UPDATE DeliveryOrder_Box SET  " + columns + " WHERE " + where;
//        return DC.ExecuteNonQuery(sql)
//    }


    public static JsonObject getDataRow(String sql) {
        JsonObject jsonObject = null;
        String result = null;
        String webMethodName = "GetAndroidData";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        String crpSql = "";
        try {
            crpSql = EncryptDecryptUtil.encryptToBase64(sql, key);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }

        AddPropertyInfo(propertyInfos, "CryptSQL", crpSql);
        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapPrimitive response = null;
        try {
            response = (SoapPrimitive) envelope.getResponse();
        } catch (SoapFault soapFault) {
            soapFault.printStackTrace();
        }
        if (response != null) {
            result = response.toString();
            try {
                JsonArray jsonArray = (JsonArray) new JsonParser().parse(result);
                jsonObject = jsonArray.get(0).getAsJsonObject();
            } catch (Exception ex) {
                ex.printStackTrace();
            }

        }
        return jsonObject;
    }

    public static List<JsonObject> getJsonList(String SQL) {
        String resultData = getJsonDataBySQL(SQL);
        if (resultData == null) {
            return null;
        }
        //变成List
        List<JsonObject> jsonObjectList = ConvertJstring2List(resultData);
        //结果
        return jsonObjectList;

    }


    public static String getVersionCode() {
//        http://172.16.2.20:8002/WebService.asmx/ReadApkVersion
        String webMethodName = "ReadApkVersion";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        SoapSerializationEnvelope envelope = tempinvokeSupplierWS(propertyInfos, webMethodName, "http://172.16.2.20:8002/WebService.asmx");
//        Object response = null;
        SoapObject response = null;
        try {
//            response = (SoapPrimitive) envelope.getResponse();
            response = (SoapObject) envelope.getResponse();
            SoapObject result = (SoapObject) envelope.bodyIn;

        } catch (SoapFault soapFault) {
            soapFault.printStackTrace();
        }
        if (response != null) {
            return response.toString();
        }
        return "";
    }

    public static List<BUItemBean> getBUBeanList(String SQL) {
        String resultData = getJsonDataBySQL(SQL);
        if (resultData == null) {
            return null;
        }
        //变成List
//        List<JsonObject> ojsonObjectList = ConvertJstring2List(resultData);
//        BUItemBean buItemBean = JsonUtil.parseJsonToObject(resultData, BUItemBean.class);
        Type type = new TypeToken<List<BUItemBean>>() {
        }.getType();
        List<BUItemBean> list = JsonUtil.parseJsonToObject(resultData, type);
        //结果
        return list;

    }

    /**
     * 获取可录入单据的权限的人
     */
    public static List<StockPermittedBean> getStockInPermittedHRIDList(String Sql) {
        String resultData = getJsonDataBySQL(Sql);
        if (resultData == null) {
            return null;
        }
        //变成List
//        List<JsonObject> ojsonObjectList = ConvertJstring2List(resultData);
//        BUItemBean buItemBean = JsonUtil.parseJsonToObject(resultData, BUItemBean.class);
        Type type = new TypeToken<List<StockPermittedBean>>() {
        }.getType();
        List<StockPermittedBean> list = JsonUtil.parseJsonToObject(resultData, type);
        //结果
        return list;
    }

    public static <T> List<T> getCommonItemBeanList(String SQL, T t) {
        String resultData = getJsonDataBySQL(SQL);
        if (resultData == null) {
            return null;
        }
        //变成List
//        List<JsonObject> ojsonObjectList = ConvertJstring2List(resultData);
//        BUItemBean buItemBean = JsonUtil.parseJsonToObject(resultData, BUItemBean.class);
        Type type = new TypeToken<List<T>>() {
        }.getType();
        List<T> list = JsonUtil.parseJsonToObject(resultData, type);
        //结果
        return list;

    }

    public static List<DepartmentBean> getDepartmentBeanList(String SQL) {
        String resultData = getJsonDataBySQL(SQL);
        if (resultData == null) {
            return null;
        }
        //变成List
//        List<JsonObject> ojsonObjectList = ConvertJstring2List(resultData);
//        BUItemBean buItemBean = JsonUtil.parseJsonToObject(resultData, BUItemBean.class);
        Type type = new TypeToken<List<DepartmentBean>>() {
        }.getType();
        List<DepartmentBean> list = JsonUtil.parseJsonToObject(resultData, type);
        //结果
        return list;

    }

    public static List<PanDianItemBean> getPanDianBeanList(String SQL) {
        String resultData = getJsonDataBySQL(SQL);
        if (resultData == null) {
            return null;
        }
        //变成List
//        List<JsonObject> ojsonObjectList = ConvertJstring2List(resultData);
//        BUItemBean buItemBean = JsonUtil.parseJsonToObject(resultData, BUItemBean.class);
        Type type = new TypeToken<List<PanDianItemBean>>() {
        }.getType();
        List<PanDianItemBean> list = JsonUtil.parseJsonToObject(resultData, type);
        //结果
        return list;

    }

    public static List<SendGoodsSearchItemBean> getSendGoodsItemBeanList(String SQL) {
        String resultData = getJsonDataBySQL(SQL);
        if (resultData == null) {
            return null;
        }
        //变成List
//        List<JsonObject> ojsonObjectList = ConvertJstring2List(resultData);
//        BUItemBean buItemBean = JsonUtil.parseJsonToObject(resultData, BUItemBean.class);
        Type type = new TypeToken<List<SendGoodsSearchItemBean>>() {
        }.getType();
        List<SendGoodsSearchItemBean> list = JsonUtil.parseJsonToObject(resultData, type);
        //结果
        return list;

    }

    public static List<ResearchItemBean> getResearchItemBeanList(String SQL) {
        String resultData = getJsonDataBySQL(SQL);
        if (resultData == null) {
            return null;
        }
        //变成List
//        List<JsonObject> ojsonObjectList = ConvertJstring2List(resultData);
//        BUItemBean buItemBean = JsonUtil.parseJsonToObject(resultData, BUItemBean.class);
        Type type = new TypeToken<List<ResearchItemBean>>() {
        }.getType();
        List<ResearchItemBean> list = JsonUtil.parseJsonToObject(resultData, type);
        //结果
        return list;

    }

    private static String getJsonDataBySQL(String SQL) {
        WsResult result = getDataTable(SQL);
        if (result == null) {
            return null;
        }
        if (!result.getResult()) {
            return null;
        }
        String resultData = result.getErrorInfo();
        if (resultData.isEmpty() || resultData.equalsIgnoreCase("null")) {
            return null;
        }
        return resultData;
    }

    public static List<JsonObject> ConvertJstring2List(String js) {
        //变成List
        JsonArray jsonArray = (JsonArray) new JsonParser().parse(js);
        Iterator<JsonElement> iter = jsonArray.iterator();
        List<JsonObject> objs = new ArrayList<JsonObject>();
        while (iter.hasNext()) {
            JsonObject obj = iter.next().getAsJsonObject();
            objs.add(obj);
        }
        return objs;
    }


    public static WsResult getERPObject(String ObjectName, String IDValue) {


        String webMethodName = "op_Get_ERP_Object";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        String crpObjectName = "";
        String crpIDValue = "";
        try {
            crpObjectName = EncryptDecryptUtil.encryptToBase64(ObjectName, key);
            crpIDValue = EncryptDecryptUtil.encryptToBase64(IDValue, key);

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }

        AddPropertyInfo(propertyInfos, "ObjectName", crpObjectName);
        AddPropertyInfo(propertyInfos, "IDValue", crpIDValue);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);

        SoapObject obj = (SoapObject) envelope.bodyIn;

        WsResult result = getWS_Result(obj);

        if (result.getResult()) {
            String js = result.getErrorInfo();
            //变成List
            JsonObject jsonObject = (JsonObject) new JsonParser().parse(js);

            result.setJsonObject(jsonObject);
            /*Iterator<JsonElement> iter = jsonArray.iterator();
            List<JsonObject> objs = new ArrayList<JsonObject>();


            while(iter.hasNext())
            {
                JsonObject jobj = iter.next().getAsJsonObject();
                objs.add(jobj);

            }*/

        }
        return result;
    }


    public static WsResult getShbCommunicationFun(String ObjectName, String FunctionName, Object X[]) {


        String webMethodName = "op_Exe_SHB_Communication_Fun";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        String crpObjectName = "";
        String crpFunctionName = "";
        try {
            crpObjectName = EncryptDecryptUtil.encryptToBase64(ObjectName, key);
            crpFunctionName = EncryptDecryptUtil.encryptToBase64(FunctionName, key);

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }

        Gson gson = new Gson();
        String JsonPara = gson.toJson(X);

        AddPropertyInfo(propertyInfos, "ObjectName", crpObjectName);
        AddPropertyInfo(propertyInfos, "FunctionName", crpFunctionName);
        AddPropertyInfo(propertyInfos, "JsonPara", JsonPara);


        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);

        SoapObject obj = (SoapObject) envelope.bodyIn;

        WsResult result = getWS_Result(obj);


        return result;
    }

    public static Bitmap getHRPhoto(int HR_ID) {
        byte[] result = null;
        Bitmap bitmap = null;
        String webMethodName = "op_Get_HR_Photo100";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        AddPropertyInfo(propertyInfos, "HR_ID", HR_ID);
        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapPrimitive response = null;
        try {
            response = (SoapPrimitive) envelope.getResponse();
        } catch (SoapFault soapFault) {
            soapFault.printStackTrace();
        }
        if (response != null) {
            byte[] bytes = Base64.decode(response.toString(), Base64.NO_WRAP);
            result = bytes;
            try {
                BitmapFactory.Options options = new BitmapFactory.Options();
                bitmap = ImageDispose.getPicFromBytes(result, options);
            } catch (Exception ex) {
            }
        }
        return bitmap;
    }

    public static WsResult getTryLogin(String name, String pw) {
        return getTryLogin(name, pw, true);
    }

    private static WsResult getTryLogin(String name, String pw, boolean withEntryContext) {
        String webMethodName = withEntryContext ? "op_Android_LoginWithEntryContext" : "op_Try_Login";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        String crpName = "";
        String crpPw = "";
        try {
//            String newp = EncryptDecryptUtil.encode(pw);
            crpName = EncryptDecryptUtil.encryptToBase64(name, key);
            crpPw = EncryptDecryptUtil.encryptToBase64(pw, key);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
        AddPropertyInfo(propertyInfos, "HR_Name", crpName);
        AddPropertyInfo(propertyInfos, "PW", crpPw);

        //记录机器访问的ip服务
        String finalUrl = UserSingleton.get().isTestEnvironment() ? URL_Test : URL;
        if (UserSingleton.get().isCurrentInnerNetLink() || TextUtils.equals(Current_Net_Link, "Intranet")) {
//            finalUrl = UserSingleton.get().isServerBack() ? "http://172.16.1.24:8100/Test_Wss/Service.svc" : "http://172.16.1.80:8100/Test_Wss/Service.svc";
            finalUrl = UserSingleton.get().isTestEnvironment() ? "http://172.16.1.26:8100/Test_Wss_Test_Environment/Service.svc" : "http://172.16.1.26:8100/Test_Wss/Service.svc";

        } else {
//            finalUrl = UserSingleton.get().isServerBack() ? URL_BackUp : URL;

        }
        AddPropertyInfo(propertyInfos, "IP_Server_Address", finalUrl);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName, 15000);


        //20210421 解决 登录闪退的问题
        if (envelope.bodyIn instanceof SoapFault) {
            SoapFault fault = (SoapFault) envelope.bodyIn;
            if (withEntryContext && fault.faultcode != null && fault.faultcode.endsWith("ActionNotSupported")) {
                return getTryLogin(name, pw, false);
            }
            WsResult result = new WsResult();
            result.setResult(false);
            result.setErrorInfo(fault.faultstring);
            result.setResult(false);
            return result;
        } else {
//            SoapObject obj = (SoapObject) envelope.bodyIn;
//            WsResult ws_result = Get_WS_Result(obj);
//            return ws_result;

            SoapObject obj = (SoapObject) envelope.bodyIn;
            WsResult result = new WsResult();
            if (obj != null) {
                int count = obj.getPropertyCount();
                SoapObject obj2;
                for (int i = 0; i < count; i++) {
                    obj2 = (SoapObject) obj.getProperty(i);
                    result.setResult(Boolean.parseBoolean(obj2.getProperty("Result").toString()));
                    if (!result.getResult()) {
                        result.setErrorInfo(obj2.getProperty("ErrorInfo").toString());
                    } else {
                        result.setID(Long.parseLong(obj2.getProperty("ID").toString()));
                        if (withEntryContext) {
                            String context = obj2.hasProperty("Info") && obj2.getProperty("Info") != null
                                    ? obj2.getProperty("Info").toString() : "";
                            // 新登录方法回执缺字段时保留失败标记，不能悄悄切回旧SQL权限名单。
                            result.setInfo(TextUtils.isEmpty(context) ? "{}" : context);
                        }
                        if (obj2.getProperty("HR_NO") != null) {
                            result.setHR_NO(obj2.getProperty("HR_NO").toString());
                        }
                        if (obj2.getProperty("HR_IDCard_NO") != null) {
                            result.setHR_IDCardNO(obj2.getProperty("HR_IDCard_NO").toString());
                        }
                    }
                }

            } else {
                result.setResult(false);
                result.setErrorInfo("无法访问服务器，请检查网络连接是否正常");
            }
            return result;
        }


//        return null;
    }


    public static WsResult getTryLogin_Test(String name, String pw) {
        String webMethodName = "op_Try_Login_Test";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        String crpName = "";
        String crpPw = "";
        try {
//            String newp = EncryptDecryptUtil.encode(pw);
            crpName = EncryptDecryptUtil.encryptToBase64(name, key);
            crpPw = EncryptDecryptUtil.encryptToBase64(pw, key);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
        AddPropertyInfo(propertyInfos, "HR_Name", crpName);
        AddPropertyInfo(propertyInfos, "PW", crpPw);

        //记录机器访问的ip服务
        String finalUrl = URL_Test;
        if (UserSingleton.get().isCurrentInnerNetLink() || TextUtils.equals(Current_Net_Link, "Intranet")) {
//            finalUrl = UserSingleton.get().isServerBack() ? "http://172.16.1.24:8100/Test_Wss/Service.svc" : "http://172.16.1.80:8100/Test_Wss/Service.svc";
            finalUrl = "http://172.16.1.26:8100/Test_Wss_Test_Environment/Service.svc";

        } else {
//            finalUrl = UserSingleton.get().isServerBack() ? URL_BackUp : URL;

        }
        AddPropertyInfo(propertyInfos, "IP_Server_Address", finalUrl);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);


        //20210421 解决 登录闪退的问题
        if (envelope.bodyIn instanceof SoapFault) {
            WsResult result = new WsResult();
            result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
            result.setResult(false);
            return result;
        } else {
//            SoapObject obj = (SoapObject) envelope.bodyIn;
//            WsResult ws_result = Get_WS_Result(obj);
//            return ws_result;

            SoapObject obj = (SoapObject) envelope.bodyIn;
            WsResult result = new WsResult();
            if (obj != null) {
                int count = obj.getPropertyCount();
                SoapObject obj2;
                for (int i = 0; i < count; i++) {
                    obj2 = (SoapObject) obj.getProperty(i);
                    result.setResult(Boolean.parseBoolean(obj2.getProperty("Result").toString()));
                    if (!result.getResult()) {
                        result.setErrorInfo(obj2.getProperty("ErrorInfo").toString());
                    } else {
                        result.setID(Long.parseLong(obj2.getProperty("ID").toString()));
                        if (obj2.getProperty("HR_NO") != null) {
                            result.setHR_NO(obj2.getProperty("HR_NO").toString());
                        }
                        if (obj2.getProperty("HR_IDCard_NO") != null) {
                            result.setHR_IDCardNO(obj2.getProperty("HR_IDCard_NO").toString());
                        }
                    }
                }

            } else {
                result.setResult(false);
                result.setErrorInfo("无法访问服务器，请检查网络连接是否正常");
            }
            return result;
        }


//        return null;
    }


    public static boolean op_TopBox_Depack(String SMT_ID, List<Long> chidlBoxIDList, boolean isChildSMM) {

        String webMethodName = "op_TopBox_Depack_SMLi";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        AddPropertyInfo(propertyInfos, "SMT_ID", SMT_ID);
//        AddPropertyInfo(propertyInfos, "SMLi_ID_List", chidlBoxIDList);
        AddPropertyInfo(propertyInfos, "SMLi", chidlBoxIDList);
        if (isChildSMM) {
            webMethodName = "op_TopBox_Depack_SMM";
            propertyInfos = new ArrayList<>();
            AddPropertyInfo(propertyInfos, "SMT_ID", SMT_ID);
//            AddPropertyInfo(propertyInfos, "SMM_ID_List", chidlBoxIDList);
            AddPropertyInfo(propertyInfos, "SMM_ID", chidlBoxIDList);
        }

//        //记录机器访问的ip服务
//        String finalUrl = URL;
//        if (UserSingleton.get().isCurrentInnerNetLink() || TextUtils.equals(Current_Net_Link,"Intranet")){
//            finalUrl = UserSingleton.get().isServerBack() ? "http://172.16.1.24:8100/Test_Wss/Service.svc" : "http://172.16.1.80:8100/Test_Wss/Service.svc";
//
//        }else{
//            finalUrl = UserSingleton.get().isServerBack()? URL_BackUp : URL;
//
//        }
//        AddPropertyInfo(propertyInfos, "IP_Server_Address", finalUrl);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);


        SoapPrimitive response = null;
        try {
            response = (SoapPrimitive) envelope.getResponse();
        } catch (SoapFault soapFault) {
            soapFault.printStackTrace();
        }
        if (response != null && TextUtils.equals(response.toString().toLowerCase(), "true")) {
            return true;
        } else {
            return false;
        }

//        //20210421 解决 登录闪退的问题 // TODO: 2023/4/13  这里不能用这些
//        if (envelope.bodyIn instanceof SoapFault) {
//            WsResult result = new WsResult();
//            result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
//            result.setResult(false);
//            return result;
//        } else {
////            SoapObject obj = (SoapObject) envelope.bodyIn;
////            WsResult ws_result = Get_WS_Result(obj);
////            return ws_result;
//
//            SoapObject obj = (SoapObject) envelope.bodyIn;
//            WsResult result = new WsResult();
//            if (obj != null) {
//                int count = obj.getPropertyCount();
//                SoapObject obj2;
//                for (int i = 0; i < count; i++) {
//                    obj2 = (SoapObject) obj.getProperty(i);
//                    result.setResult(Boolean.parseBoolean(obj2.getProperty("Result").toString()));
//                    if (!result.getResult()) {
//                        result.setErrorInfo(obj2.getProperty("ErrorInfo").toString());
//                    } else {
//                        result.setID(Long.parseLong(obj2.getProperty("ID").toString()));
////                    result.setHR_NO(obj2.getProperty("HR_NO").toString());
////                    result.setHR_IDCardNO(obj2.getProperty("HR_IDCard_NO").toString());
//                    }
//                }
//
//            } else {
//                result.setResult(false);
//                result.setErrorInfo("无法访问服务器，请检查网络连接是否正常");
//            }
//            return result;
//        }


//        return null;
//        return false;
    }

    public static WsResult verifyHRAndRegisterNuclein(int HR_ID, String HR_NO) {
        String webMethodName = "checkNucleinAndRegister";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        AddPropertyInfo(propertyInfos, "HR_ID", HR_ID);
        AddPropertyInfo(propertyInfos, "HR_NO", HR_NO);
        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        if (envelope != null) {
            if (envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
                result.setResult(false);
                return result;
            } else {
                SoapObject obj = (SoapObject) envelope.bodyIn;
                WsResult ws_result = Get_WS_Result(obj);
                return ws_result;
            }
        }
        return null;
    }

    public static WsResult getHRIDNO() {
        String webMethodName = "getHRIDNO";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        AddPropertyInfo(propertyInfos, "HR_ID", UserSingleton.get().getHRID());
        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;
        WsResult result = new WsResult();
        if (obj != null) {
            int count = obj.getPropertyCount();
            SoapObject obj2;
            for (int i = 0; i < count; i++) {
                obj2 = (SoapObject) obj.getProperty(i);
                result.setResult(Boolean.parseBoolean(obj2.getProperty("Result").toString()));
                if (!result.getResult()) {
                    result.setErrorInfo(obj2.getProperty("ErrorInfo").toString());
                } else {
                    result.setHR_NO(obj2.getProperty("HR_NO").toString());
                    result.setHR_IDCardNO(obj2.getProperty("HR_IDCard_NO").toString());
                }
            }

        } else {
            result.setResult(false);
            result.setErrorInfo("无法访问服务器，请检查网络连接是否正常");
        }
        return result;
    }


    public static WsResult GetSaveFinishedProductCodeDataByMes(String carton) {
        String webMethodName = "GetSaveFinishedProductCodeDataByMes";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        AddPropertyInfo(propertyInfos, "productCode", carton);
        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;
        WsResult result = new WsResult();
        if (obj != null) {
            int count = obj.getPropertyCount();
            SoapObject obj2;
            for (int i = 0; i < count; i++) {
                obj2 = (SoapObject) obj.getProperty(i);
                result.setResult(Boolean.parseBoolean(obj2.getProperty("Result").toString()));
                if (!result.getResult()) {
                    result.setErrorInfo(obj2.getProperty("ErrorInfo").toString());
                } else {
                    result.setErrorInfo(obj2.getProperty("ErrorInfo").toString());
                }
            }

        } else {
            result.setResult(false);
            result.setErrorInfo("无法访问服务器，请检查网络连接是否正常");
        }
        return result;
    }

    //获取Mes数据，只是为了出库，拿 到数量，ps_id信息
    public static WsResult GetSaveFinishedProductCodeDataByMesForSaleOut(String carton) {
        String webMethodName = "GetSaveFinishedProductCodeDataByMesForSaleOut";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        AddPropertyInfo(propertyInfos, "productCode", carton);
        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;
        WsResult result = new WsResult();
        if (obj != null) {
            int count = obj.getPropertyCount();
            SoapObject obj2;
            for (int i = 0; i < count; i++) {
                obj2 = (SoapObject) obj.getProperty(i);
                result.setResult(Boolean.parseBoolean(obj2.getProperty("Result").toString()));
                if (!result.getResult()) {
                    result.setErrorInfo(obj2.getProperty("ErrorInfo").toString());
                } else {
                    result.setErrorInfo(obj2.getProperty("ErrorInfo").toString());
                }
            }

        } else {
            result.setResult(false);
            result.setErrorInfo("无法访问服务器，请检查网络连接是否正常");
        }
        return result;
    }


    public static String getQueryInv(int Bu_ID, int Ac_Type, String F, int PageNi, int NumberInPage) {
        String result = null;
        String webMethodName = "op_Query_Proudct_Inv";
        ArrayList<PropertyInfo> propertyInfoList = new ArrayList<>();

        AddPropertyInfo(propertyInfoList, "Bu_ID", Bu_ID);
        AddPropertyInfo(propertyInfoList, "Ac_Type", Ac_Type);
        AddPropertyInfo(propertyInfoList, "F", F);
        AddPropertyInfo(propertyInfoList, "PageNi", PageNi);
        AddPropertyInfo(propertyInfoList, "NumberInPage", NumberInPage);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfoList, webMethodName);
        SoapPrimitive response = null;

        try {
            response = (SoapPrimitive) envelope.getResponse();
        } catch (SoapFault soapFault) {
            soapFault.printStackTrace();
        }
        if (response != null) {
            result = response.toString();
        }

        return result;
    }

    //2024-02-28 john添加零件大区库存汇总查询
    public static String getQueryPartBigAreaItem(int Bu_ID, int Item_ID) {
        String result = null;
        String webMethodName = "op_Query_Part_Big_Area_Inv_Item";
        ArrayList<PropertyInfo> propertyInfoList = new ArrayList<>();
        AddPropertyInfo(propertyInfoList, "Bu_ID", Bu_ID);
        AddPropertyInfo(propertyInfoList, "Item_ID", Item_ID);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfoList, webMethodName);
        SoapPrimitive response = null;
        try {
            response = (SoapPrimitive) envelope.getResponse();
        } catch (SoapFault soapFault) {
            soapFault.printStackTrace();
        }
        if (response != null) {
            result = response.toString();
        }
        return result;
    }

    //2024-02-28 john添加零件大区库存汇总查询子集
    public static String getQueryPartBigAreaSubInv(int Bu_ID, int Item_ID,int ISL_ID) {
        String result = null;
        String webMethodName = "op_Query_Part_Big_Area_Sub_Inv";
        ArrayList<PropertyInfo> propertyInfoList = new ArrayList<>();
        AddPropertyInfo(propertyInfoList, "Bu_ID", Bu_ID);
        AddPropertyInfo(propertyInfoList, "Item_ID", Item_ID);
        AddPropertyInfo(propertyInfoList, "ISL_ID", ISL_ID);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfoList, webMethodName);
        SoapPrimitive response = null;
        try {
            response = (SoapPrimitive) envelope.getResponse();
        } catch (SoapFault soapFault) {
            soapFault.printStackTrace();
        }
        if (response != null) {
            result = response.toString();
        }
        return result;
    }

    public static String getQueryPartInvItem(int Bu_ID, int Item_ID) {
        String result = null;
        String webMethodName = "op_Query_Part_Inv_Item";
        ArrayList<PropertyInfo> propertyInfoList = new ArrayList<>();
        AddPropertyInfo(propertyInfoList, "Bu_ID", Bu_ID);
        AddPropertyInfo(propertyInfoList, "Item_ID", Item_ID);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfoList, webMethodName);
        SoapPrimitive response = null;
        try {
            response = (SoapPrimitive) envelope.getResponse();
        } catch (SoapFault soapFault) {
            soapFault.printStackTrace();
        }
        if (response != null) {
            result = response.toString();
        }
        return result;
    }

    public static String getQueryProductInvItem(int Bu_ID, int PS_ID) {
        String result = null;
        String webMethodName = "op_Query_Product_Inv_Item";
        ArrayList<PropertyInfo> propertyInfoList = new ArrayList<>();
        AddPropertyInfo(propertyInfoList, "Bu_ID", Bu_ID);
        AddPropertyInfo(propertyInfoList, "PS_ID", PS_ID);
        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfoList, webMethodName);
        SoapPrimitive response = null;
        try {
            response = (SoapPrimitive) envelope.getResponse();
        } catch (SoapFault soapFault) {
            soapFault.printStackTrace();
        }
        if (response != null) {
            result = response.toString();
        }
        return result;
    }

    public static String getQueryProductPackInv(int Bu_ID, String filterText) {
        String result = null;
        String webMethodName = "op_Query_Product_Inv_Item_Pallet";
        ArrayList<PropertyInfo> propertyInfoList = new ArrayList<>();
        AddPropertyInfo(propertyInfoList, "Bu_ID", Bu_ID);
        AddPropertyInfo(propertyInfoList, "filterText", filterText);
        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfoList, webMethodName);
        SoapPrimitive response = null;
        try {
            response = (SoapPrimitive) envelope.getResponse();
        } catch (SoapFault soapFault) {
            soapFault.printStackTrace();
        }
        if (response != null) {
            result = response.toString();
        }
        return result;
    }

    //    无包装
    public static String getQueryProductUNPackInv(int Bu_ID, String filterText) {
        String result = null;
        String webMethodName = "op_Query_Product_Inv_Item_Not_Pallet";
        ArrayList<PropertyInfo> propertyInfoList = new ArrayList<>();
        AddPropertyInfo(propertyInfoList, "Bu_ID", Bu_ID);
        AddPropertyInfo(propertyInfoList, "filterText", filterText);
        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfoList, webMethodName);
        SoapPrimitive response = null;
        try {
            response = (SoapPrimitive) envelope.getResponse();
        } catch (SoapFault soapFault) {
            soapFault.printStackTrace();
        }
        if (response != null) {
            result = response.toString();
        }
        return result;
    }

    public static WsResult op_Commit_Update_Lot_Description(int operationHRID, int LotID, String Description) {
        String webMethodName = "op_Update_Lot_Description";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        AddPropertyInfo(propertyInfos, "Editor", operationHRID);
        AddPropertyInfo(propertyInfos, "LotID", LotID);
        AddPropertyInfo(propertyInfos, "Description", Description);
        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;
        WsResult result = getWS_Result(obj);
        return result;
    }

    public static String getMobileVersion() {
        System.out.println("Polling...");
        String nameSpace = "http://tempuri.org/";
//        String serviceURL = "http://******:8001/ChargeService.asmx";
        String serviceURL = "http://172.16.2.20:8002/WebService.asmx";
//        String methodName = "GetPhoneUnCharged";
        String methodName = "ReadApkVersion";
//        String soapAction = "http://tempuri.org/GetPhoneUnCharged";
        String soapAction = "http://tempuri.org/ReadApkVersion";
        SoapObject request = new SoapObject(nameSpace, methodName);
        SoapSerializationEnvelope envelope = new SoapSerializationEnvelope(SoapEnvelope.VER11);
        envelope.bodyOut = request;
        envelope.dotNet = true;
        HttpTransportSE ht = new HttpTransportSE(serviceURL);
        ht.debug = false;
        try {
            ht.call(soapAction, envelope);
            if (envelope.getResponse() != null) {
                String result = envelope.getResponse().toString();
                Log.d("result", result);
//                Gson gson = new Gson();
//                List<cha_phonechargedto> ps = gson.fromJson(result, new TypeToken<List<cha_phonechargedto>>() {
//                }.getType());
            }
        } catch (Exception e) {
            e.printStackTrace();

        }
        return "";
    }


    public static BoxItemEntity op_Check_Commit_Sale_Out_Item_Barcode(String scanContent) {
        String webMethodName = "op_Check_Commit_Sale_Out_Item_Barcode";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        AddPropertyInfo(propertyInfos, "Bu_ID", UserSingleton.get().getUserInfo().getBu_ID());
        AddPropertyInfo(propertyInfos, "X", scanContent);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;

        BoxItemEntity box_item = new BoxItemEntity();
        if (obj != null) {
            int count = obj.getPropertyCount();
            SoapObject obj2;
            for (int i = 0; i < count; i++) {
                obj2 = (SoapObject) obj.getProperty(i);
                box_item.setResult(Boolean.parseBoolean(obj2.getProperty("Result").toString()));
                if (!box_item.getResult()) {
                    box_item.setErrorInfo(obj2.getProperty("ErrorInfo").toString());
                } else {
                    fill_box_item(box_item, obj2);
                }
            }
        }
        return box_item;
    }

    public static BoxItemEntity op_Check_Allocate_Transfer_Box(String scanContent) {
        String webMethodName = "op_Check_Allocate_Transfer_Box";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();
        AddPropertyInfo(propertyInfos, "Bu_ID", UserSingleton.get().getUserInfo().getBu_ID());
        AddPropertyInfo(propertyInfos, "X", scanContent);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;

        BoxItemEntity box_item = new BoxItemEntity();
        if (obj != null) {
            int count = obj.getPropertyCount();
            SoapObject obj2;
            for (int i = 0; i < count; i++) {
                obj2 = (SoapObject) obj.getProperty(i);
                box_item.setResult(Boolean.parseBoolean(obj2.getProperty("Result").toString()));
                if (!box_item.getResult()) {
                    box_item.setErrorInfo(obj2.getProperty("ErrorInfo").toString());
                } else {
                    fill_box_item(box_item, obj2);
                }
            }
        }
        return box_item;
    }

//    Function op_Commit_Sale_Out_Item(Bu_ID As Integer, Exer As Integer,
//                                     EntityID As Long, EntityName As String,
//                                     Item_ID As Long, IV_ID As Long,
//                                     LotID As Long, LotNo As String,
//                                     Ist_ID As Long, Sub_Ist_ID As Long,
//                                     SMLI_ID As Long, SMM_ID As Long, SMT_ID As Long,
//                                     Qty As String) As Web_Answer


    public static WsResult op_Commit_Sale_Out_Item(int Bu_ID, int Exer, long EntityID, String EntityName,
                                                   long Item_ID, long IV_ID,
                                                   long LotID, String LotNo,
                                                   long Ist_ID, long Sub_Ist_ID,
                                                   long SMLI_ID, long SMM_ID, long SMT_ID,
                                                   String Qty) {

        String webMethodName = "op_Commit_Sale_Out_Item";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        PropertyInfo propertyInfo1 = new PropertyInfo();
        propertyInfo1.setName("Bu_ID");
//        propertyInfo1.setValue(UserSingleton.get().getUserInfo().getBu_ID());
        propertyInfo1.setValue(Bu_ID);
        propertyInfo1.setType(Integer.class);
        propertyInfos.add(propertyInfo1);
        System.out.println("================================Bu_ID = " + Bu_ID);

        //// TODO: 2019/12/31 indate
        PropertyInfo propertyInfo2 = new PropertyInfo();
        propertyInfo2.setName("Exer");
//        propertyInfo2.setValue(UserSingleton.get().getHRID());
        propertyInfo2.setValue(Exer);
        propertyInfo2.setType(Long.class);
        propertyInfos.add(propertyInfo2);
        System.out.println("================================Exer = " + UserSingleton.get().getHRID());

        PropertyInfo propertyInfo20 = new PropertyInfo();
        propertyInfo20.setName("EntityID");
//        propertyInfo2.setValue(UserSingleton.get().getHRID());
        propertyInfo20.setValue(EntityID);
        propertyInfo20.setType(Long.class);
        propertyInfos.add(propertyInfo20);
        System.out.println("================================EntityID = " + EntityID);

        PropertyInfo propertyInfo21 = new PropertyInfo();
        propertyInfo21.setName("EntityName");
//        propertyInfo2.setValue(UserSingleton.get().getHRID());
        propertyInfo21.setValue(EntityName);
        propertyInfo21.setType(String.class);
        propertyInfos.add(propertyInfo21);
        System.out.println("================================EntityName = " + EntityName);

        PropertyInfo propertyInfo3 = new PropertyInfo();
        propertyInfo3.setName("Item_ID");
        propertyInfo3.setValue(Item_ID);
        propertyInfo3.setType(Long.class);
        propertyInfos.add(propertyInfo3);

        System.out.println("================================Item_ID = " + Item_ID);

        //// TODO: 2019/12/31 wc_id  ?
        PropertyInfo propertyInfo4 = new PropertyInfo();
        propertyInfo4.setName("IV_ID");
        propertyInfo4.setValue(IV_ID);
        propertyInfo4.setType(Long.class);
        propertyInfos.add(propertyInfo4);
        System.out.println("================================IV_ID = " + IV_ID);

        PropertyInfo propertyInfo5 = new PropertyInfo();
        propertyInfo5.setName("LotID");
        propertyInfo5.setValue(LotID);
        propertyInfo5.setType(Long.class);
        propertyInfos.add(propertyInfo5);
        System.out.println("================================LotID = " + LotID);

        PropertyInfo propertyInfo6 = new PropertyInfo();
        propertyInfo6.setName("LotNo");
        propertyInfo6.setValue(LotNo);
        propertyInfo6.setType(String.class);
        propertyInfos.add(propertyInfo6);
        System.out.println("================================LotNo = " + LotNo);
//
        PropertyInfo propertyInfo7 = new PropertyInfo();
        propertyInfo7.setName("Ist_ID");
        propertyInfo7.setValue(Ist_ID);
        propertyInfo7.setType(Long.class);
        propertyInfos.add(propertyInfo7);
        System.out.println("================================Ist_ID = " + Ist_ID);
//
        PropertyInfo propertyInfo8 = new PropertyInfo();
        propertyInfo8.setName("Sub_Ist_ID");
        propertyInfo8.setValue(Sub_Ist_ID);
        propertyInfo8.setType(Long.class);
        propertyInfos.add(propertyInfo8);
        System.out.println("================================Sub_Ist_ID = " + Sub_Ist_ID);


//        long LotID, String LotNo,
//        long Ist_ID, long Sub_Ist_ID,
//        long SMLI_ID, long SMM_ID, long SMT_ID,
//        double Qty, String txtEntity, String txtRecord, String Remark, int WC_ID
        PropertyInfo propertyInfo9 = new PropertyInfo();
        propertyInfo9.setName("SMLI_ID");
        propertyInfo9.setValue(SMLI_ID);
        propertyInfo9.setType(Long.class);
        propertyInfos.add(propertyInfo9);
        System.out.println("================================SMLI_ID = " + SMLI_ID);
//
        PropertyInfo propertyInfo10 = new PropertyInfo();
        propertyInfo10.setName("SMM_ID");
//        propertyInfo10.setValue(subProductItemEntity.getQty());
//        propertyInfo10.setValue(Double.valueOf(subProductItemEntity.getQty()));
//        propertyInfo10.setValue(subProductItemEntity.getQty());
//        propertyInfo10.setType(Double.class);
//        propertyInfo10.setType(Float.class);
        propertyInfo10.setValue(SMM_ID);
        propertyInfo10.setType(Long.class);
        propertyInfos.add(propertyInfo10);
        System.out.println("================================SMM_ID = " + SMM_ID);

//        ManuLotNo , ManuDate As Date,
        // Ist_ID , Remark , Recorder , RecorderName
        PropertyInfo propertyInfo11 = new PropertyInfo();
        propertyInfo11.setName("SMT_ID");
        propertyInfo11.setValue(SMT_ID);
        propertyInfo11.setType(Long.class);
        propertyInfos.add(propertyInfo11);
        System.out.println("================================SMT_ID = " + SMT_ID);


        PropertyInfo propertyInfo16 = new PropertyInfo();
        propertyInfo16.setName("Qty");
//        propertyInfo10.setValue(subProductItemEntity.getQty());
//        propertyInfo10.setValue(Double.valueOf(subProductItemEntity.getQty()));
//        propertyInfo10.setValue(subProductItemEntity.getQty());
//        propertyInfo10.setType(Double.class);
//        propertyInfo10.setType(Float.class);
        propertyInfo16.setValue(Qty);
//        propertyInfo16.setType(Integer.class);
        propertyInfo16.setType(String.class);
        propertyInfos.add(propertyInfo16);
        System.out.println("================================InQty = " + Qty);


        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        if (envelope != null) {
            if (envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
                result.setResult(false);
                return result;
            } else {
                SoapObject obj = (SoapObject) envelope.bodyIn;
                WsResult ws_result = Get_WS_Result(obj);
                return ws_result;
            }
        }

        return null;

    }

    public static WsResult op_Commit_Sale_Out_Item_Remark(int Bu_ID, int Exer, long EntityID, String EntityName,
                                                   long Item_ID, long IV_ID,
                                                   long LotID, String LotNo,
                                                   long Ist_ID, long Sub_Ist_ID,
                                                   long SMLI_ID, long SMM_ID, long SMT_ID,
                                                   String Qty,String Remark) {

        String webMethodName = "op_Commit_Sale_Out_Item_Remark";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        PropertyInfo propertyInfo1 = new PropertyInfo();
        propertyInfo1.setName("Bu_ID");
//        propertyInfo1.setValue(UserSingleton.get().getUserInfo().getBu_ID());
        propertyInfo1.setValue(Bu_ID);
        propertyInfo1.setType(Integer.class);
        propertyInfos.add(propertyInfo1);
        System.out.println("================================Bu_ID = " + Bu_ID);

        //// TODO: 2019/12/31 indate
        PropertyInfo propertyInfo2 = new PropertyInfo();
        propertyInfo2.setName("Exer");
//        propertyInfo2.setValue(UserSingleton.get().getHRID());
        propertyInfo2.setValue(Exer);
        propertyInfo2.setType(Long.class);
        propertyInfos.add(propertyInfo2);
        System.out.println("================================Exer = " + UserSingleton.get().getHRID());

        PropertyInfo propertyInfo20 = new PropertyInfo();
        propertyInfo20.setName("EntityID");
//        propertyInfo2.setValue(UserSingleton.get().getHRID());
        propertyInfo20.setValue(EntityID);
        propertyInfo20.setType(Long.class);
        propertyInfos.add(propertyInfo20);
        System.out.println("================================EntityID = " + EntityID);

        PropertyInfo propertyInfo21 = new PropertyInfo();
        propertyInfo21.setName("EntityName");
//        propertyInfo2.setValue(UserSingleton.get().getHRID());
        propertyInfo21.setValue(EntityName);
        propertyInfo21.setType(String.class);
        propertyInfos.add(propertyInfo21);
        System.out.println("================================EntityName = " + EntityName);

        PropertyInfo propertyInfo3 = new PropertyInfo();
        propertyInfo3.setName("Item_ID");
        propertyInfo3.setValue(Item_ID);
        propertyInfo3.setType(Long.class);
        propertyInfos.add(propertyInfo3);

        System.out.println("================================Item_ID = " + Item_ID);

        //// TODO: 2019/12/31 wc_id  ?
        PropertyInfo propertyInfo4 = new PropertyInfo();
        propertyInfo4.setName("IV_ID");
        propertyInfo4.setValue(IV_ID);
        propertyInfo4.setType(Long.class);
        propertyInfos.add(propertyInfo4);
        System.out.println("================================IV_ID = " + IV_ID);

        PropertyInfo propertyInfo5 = new PropertyInfo();
        propertyInfo5.setName("LotID");
        propertyInfo5.setValue(LotID);
        propertyInfo5.setType(Long.class);
        propertyInfos.add(propertyInfo5);
        System.out.println("================================LotID = " + LotID);

        PropertyInfo propertyInfo6 = new PropertyInfo();
        propertyInfo6.setName("LotNo");
        propertyInfo6.setValue(LotNo);
        propertyInfo6.setType(String.class);
        propertyInfos.add(propertyInfo6);
        System.out.println("================================LotNo = " + LotNo);
//
        PropertyInfo propertyInfo7 = new PropertyInfo();
        propertyInfo7.setName("Ist_ID");
        propertyInfo7.setValue(Ist_ID);
        propertyInfo7.setType(Long.class);
        propertyInfos.add(propertyInfo7);
        System.out.println("================================Ist_ID = " + Ist_ID);
//
        PropertyInfo propertyInfo8 = new PropertyInfo();
        propertyInfo8.setName("Sub_Ist_ID");
        propertyInfo8.setValue(Sub_Ist_ID);
        propertyInfo8.setType(Long.class);
        propertyInfos.add(propertyInfo8);
        System.out.println("================================Sub_Ist_ID = " + Sub_Ist_ID);


//        long LotID, String LotNo,
//        long Ist_ID, long Sub_Ist_ID,
//        long SMLI_ID, long SMM_ID, long SMT_ID,
//        double Qty, String txtEntity, String txtRecord, String Remark, int WC_ID
        PropertyInfo propertyInfo9 = new PropertyInfo();
        propertyInfo9.setName("SMLI_ID");
        propertyInfo9.setValue(SMLI_ID);
        propertyInfo9.setType(Long.class);
        propertyInfos.add(propertyInfo9);
        System.out.println("================================SMLI_ID = " + SMLI_ID);
//
        PropertyInfo propertyInfo10 = new PropertyInfo();
        propertyInfo10.setName("SMM_ID");
//        propertyInfo10.setValue(subProductItemEntity.getQty());
//        propertyInfo10.setValue(Double.valueOf(subProductItemEntity.getQty()));
//        propertyInfo10.setValue(subProductItemEntity.getQty());
//        propertyInfo10.setType(Double.class);
//        propertyInfo10.setType(Float.class);
        propertyInfo10.setValue(SMM_ID);
        propertyInfo10.setType(Long.class);
        propertyInfos.add(propertyInfo10);
        System.out.println("================================SMM_ID = " + SMM_ID);

//        ManuLotNo , ManuDate As Date,
        // Ist_ID , Remark , Recorder , RecorderName
        PropertyInfo propertyInfo11 = new PropertyInfo();
        propertyInfo11.setName("SMT_ID");
        propertyInfo11.setValue(SMT_ID);
        propertyInfo11.setType(Long.class);
        propertyInfos.add(propertyInfo11);
        System.out.println("================================SMT_ID = " + SMT_ID);


        PropertyInfo propertyInfo16 = new PropertyInfo();
        propertyInfo16.setName("Qty");
//        propertyInfo10.setValue(subProductItemEntity.getQty());
//        propertyInfo10.setValue(Double.valueOf(subProductItemEntity.getQty()));
//        propertyInfo10.setValue(subProductItemEntity.getQty());
//        propertyInfo10.setType(Double.class);
//        propertyInfo10.setType(Float.class);
        propertyInfo16.setValue(Qty);
//        propertyInfo16.setType(Integer.class);
        propertyInfo16.setType(String.class);
        propertyInfos.add(propertyInfo16);
        System.out.println("================================InQty = " + Qty);

        PropertyInfo propertyInfo17 = new PropertyInfo();
        propertyInfo17.setName("Remark");
        propertyInfo17.setValue(Remark);
        propertyInfo17.setType(String.class);
        propertyInfos.add(propertyInfo17);
        System.out.println("================================Remark = " + Remark);


        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        if (envelope != null) {
            if (envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
                result.setResult(false);
                return result;
            } else {
                SoapObject obj = (SoapObject) envelope.bodyIn;
                WsResult ws_result = Get_WS_Result(obj);
                return ws_result;
            }
        }

        return null;

    }

    public static WsResult op_Allocate_Transfer_In_Same_Company(int toBu_ID, String ScanCode,
                                                                long Item_ID, long IV_ID, String Qty,
                                                                long LotID,
                                                                long Ist_ID, long Sub_Ist_ID, String itemName, String AcLotNO,
                                                                String Version, String unit, String invQty
    ) {

        String webMethodName = "op_Allocate_Transfer_In_Same_Company";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

//        Function op_Allocate_Transfer_In_Same_Company(HR_ID As Integer, HR_Name As String,
//        FromBu_ID As Integer, ToBu_ID As Integer, ScanCode As String, Item_ID As Integer, IV_ID As Long,
//        Qty As String, LotID As Long, Ist_ID As Integer, Sub_Ist_ID As Integer,
//        Item_Name As String, AcLotNO As String, Version As String, Ac_Unit As String, InvQty As String)

        AddPropertyInfo(propertyInfos, "HR_ID", UserSingleton.get().getHRID());
        AddPropertyInfo(propertyInfos, "HR_Name", UserSingleton.get().getHRName());
        AddPropertyInfo(propertyInfos, "FromBu_ID", UserSingleton.get().getUserInfo().getBu_ID());
        AddPropertyInfo(propertyInfos, "ToBu_ID", toBu_ID);
        AddPropertyInfo(propertyInfos, "ScanCode", ScanCode);
        AddPropertyInfo(propertyInfos, "Item_ID", Item_ID);
        AddPropertyInfo(propertyInfos, "IV_ID", IV_ID);
        AddPropertyInfo(propertyInfos, "Qty", Qty);
        AddPropertyInfo(propertyInfos, "LotID", LotID);
        AddPropertyInfo(propertyInfos, "Ist_ID", Ist_ID);
        AddPropertyInfo(propertyInfos, "Sub_Ist_ID", Sub_Ist_ID);
        AddPropertyInfo(propertyInfos, "Item_Name", itemName);
        AddPropertyInfo(propertyInfos, "AcLotNO", AcLotNO);
        AddPropertyInfo(propertyInfos, "Version", Version);
        AddPropertyInfo(propertyInfos, "Ac_Unit", unit);
        AddPropertyInfo(propertyInfos, "InvQty", invQty);


        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        if (envelope != null) {
            if (envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
                result.setResult(false);
                return result;
            } else {
                SoapObject obj = (SoapObject) envelope.bodyIn;
                WsResult ws_result = Get_WS_Result(obj);
                return ws_result;
            }
        }

        return null;

    }

    public static WsResult executeAttendance(Map<String, String> map) {
        String webMethodName = "executeAttendance";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        PropertyInfo propertyInfo1 = new PropertyInfo();
        propertyInfo1.setName("HR_ID");
//        propertyInfo1.setValue(UserSingleton.get().getUserInfo().getBu_ID());
        propertyInfo1.setValue(UserSingleton.get().getHRID());
        propertyInfo1.setType(Integer.class);
        propertyInfos.add(propertyInfo1);
        System.out.println("================================HR_ID = " + UserSingleton.get().getHRID());

        //// TODO: 2019/12/31 indate
        PropertyInfo propertyInfo2 = new PropertyInfo();
        propertyInfo2.setName("HR_Name");
//        propertyInfo2.setValue(UserSingleton.get().getHRID());
        propertyInfo2.setValue(UserSingleton.get().getHRName());
        propertyInfo2.setType(Long.class);
        propertyInfos.add(propertyInfo2);
        System.out.println("================================HR_Name = " + UserSingleton.get().getHRName());

        PropertyInfo propertyInfo3 = new PropertyInfo();
        propertyInfo3.setName("day_span");
//        propertyInfo2.setValue(UserSingleton.get().getHRID());
        propertyInfo3.setValue(map.get("day_span"));
        propertyInfo3.setType(String.class);
        propertyInfos.add(propertyInfo3);
        System.out.println("================================day_span = " + map.get("day_span"));

        PropertyInfo propertyInfo4 = new PropertyInfo();
        propertyInfo4.setName("device_id");
//        propertyInfo2.setValue(UserSingleton.get().getHRID());
        propertyInfo4.setValue(map.get("device_id"));
        propertyInfo4.setType(String.class);
        propertyInfos.add(propertyInfo4);
        System.out.println("================================device_id = " + map.get("device_id"));

        PropertyInfo propertyInfo5 = new PropertyInfo();
        propertyInfo5.setName("latitude");
//        propertyInfo2.setValue(UserSingleton.get().getHRID());
        propertyInfo5.setValue(map.get("latitude"));
        propertyInfo5.setType(String.class);
        propertyInfos.add(propertyInfo5);
        System.out.println("================================latitude = " + map.get("latitude"));

        PropertyInfo propertyInfo6 = new PropertyInfo();
        propertyInfo6.setName("longitude");
//        propertyInfo2.setValue(UserSingleton.get().getHRID());
        propertyInfo6.setValue(map.get("longitude"));
        propertyInfo6.setType(String.class);
        propertyInfos.add(propertyInfo6);
        System.out.println("================================longitude = " + map.get("longitude"));

        PropertyInfo propertyInfo7 = new PropertyInfo();
        propertyInfo7.setName("address");
//        propertyInfo2.setValue(UserSingleton.get().getHRID());
        propertyInfo7.setValue(map.get("address"));
        propertyInfo7.setType(String.class);
        propertyInfos.add(propertyInfo7);
        System.out.println("================================address = " + map.get("address"));

        PropertyInfo propertyInfo8 = new PropertyInfo();
        propertyInfo8.setName("remark");
//        propertyInfo2.setValue(UserSingleton.get().getHRID());
        propertyInfo8.setValue(map.get("remark"));
        propertyInfo8.setType(String.class);
        propertyInfos.add(propertyInfo8);
        System.out.println("================================remark = " + map.get("remark"));

        PropertyInfo propertyInfo9 = new PropertyInfo();
        propertyInfo9.setName("out");
//        propertyInfo2.setValue(UserSingleton.get().getHRID());
        propertyInfo9.setValue(map.get("out"));
        propertyInfo9.setType(String.class);
        propertyInfos.add(propertyInfo9);
        System.out.println("================================out = " + map.get("out"));

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        if (envelope != null) {
            if (envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
                result.setResult(false);
                return result;
            } else {
                SoapObject obj = (SoapObject) envelope.bodyIn;
                WsResult ws_result = Get_WS_Result(obj);
                return ws_result;
            }
        }

        return null;
    }


    public static WsResult getAttendanceDetailByDay(String dayDate) {
        String webMethodName = "getAttendanceDetailByDay";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        PropertyInfo propertyInfo1 = new PropertyInfo();
        propertyInfo1.setName("HR_ID");
//        propertyInfo1.setValue(UserSingleton.get().getUserInfo().getBu_ID());
        propertyInfo1.setValue(UserSingleton.get().getHRID());
        propertyInfo1.setType(Integer.class);
        propertyInfos.add(propertyInfo1);
        System.out.println("================================HR_ID = " + UserSingleton.get().getHRID());

        //// TODO: 2019/12/31 indate
        PropertyInfo propertyInfo2 = new PropertyInfo();
        propertyInfo2.setName("dayDate");
//        propertyInfo2.setValue(UserSingleton.get().getHRID());
        propertyInfo2.setValue(dayDate);
        propertyInfo2.setType(String.class);
        propertyInfos.add(propertyInfo2);
        System.out.println("================================dayDate = " + dayDate);


        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        if (envelope != null) {
            if (envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
                result.setResult(false);
                return result;
            } else {
                SoapObject obj = (SoapObject) envelope.bodyIn;
                WsResult ws_result = Get_WS_Result(obj);
                return ws_result;
            }
        }

        return null;
    }


    public static WsResult op_Commit_MW_Backup_Rework(long mpiwc_id, String scanX, long smli_id, long smt_id,long toIstID,long toSubIstID) {
        String webMethodName = "op_Commit_MW_Backup_Rework";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        AddPropertyInfo(propertyInfos, "MPIWC_ID", mpiwc_id);
        AddPropertyInfo(propertyInfos, "HR_ID", UserSingleton.get().getHRID());
        AddPropertyInfo(propertyInfos, "ScanX", scanX);
        AddPropertyInfo(propertyInfos, "SMLI_ID", smli_id);
        AddPropertyInfo(propertyInfos, "SMT_ID", smt_id);
        AddPropertyInfo(propertyInfos, "To_Ist_ID", toIstID);
        AddPropertyInfo(propertyInfos, "To_Sub_Ist_ID", toSubIstID);


        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        if (envelope != null) {
            if (envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
                result.setResult(false);
                return result;
            } else {
                SoapObject obj = (SoapObject) envelope.bodyIn;
                WsResult ws_result = Get_WS_Result(obj);
                return ws_result;
            }
        }

        return null;
    }

    // created by code-x John
    // start: 2026-04-29 21:22:07 CST
    // end: 2026-04-29 21:23:39 CST
    public static WsResult opTransferTradeScanToAddTradePallet(int Bu_ID, long Pallet_ID, long DIII_ID, String Scan) {
        String webMethodName = "op_Transfer_Trade_Scan_To_Add_Trade_Pallet";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        AddPropertyInfo(propertyInfos, "Bu_ID", Bu_ID);
        AddPropertyInfo(propertyInfos, "Pallet_ID", Pallet_ID);
        AddPropertyInfo(propertyInfos, "DIII_ID", DIII_ID);
        AddPropertyInfo(propertyInfos, "Scan", Scan);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        if (envelope != null) {
            if (envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
                result.setResult(false);
                return result;
            } else {
                SoapObject obj = (SoapObject) envelope.bodyIn;
                WsResult ws_result = Get_WS_Result(obj);
                return ws_result;
            }
        }

        return null;
    }

    // created by code-x John
    // start: 2026-04-29 21:22:07 CST
    // end: 2026-04-29 21:23:39 CST
    public static WsResult opTransferTradeScanToAddContainerToDelivery(int Bu_ID, String Pallet_Code, long Delivery_ID, String Scan) {
        String webMethodName = "op_Transfer_Trade_Scan_To_Add_Container_To_Delivery";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        AddPropertyInfo(propertyInfos, "Bu_ID", Bu_ID);
        AddPropertyInfo(propertyInfos, "Pallet_Code", Pallet_Code);
        AddPropertyInfo(propertyInfos, "Delivery_ID", Delivery_ID);
        AddPropertyInfo(propertyInfos, "Scan", Scan);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        if (envelope != null) {
            if (envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
                result.setResult(false);
                return result;
            } else {
                SoapObject obj = (SoapObject) envelope.bodyIn;
                WsResult ws_result = Get_WS_Result(obj);
                return ws_result;
            }
        }

        return null;
    }

    // created by code-x John
    // start: 2026-04-29 21:22:07 CST
    // end: 2026-04-29 21:23:39 CST
    public static WsResult opTransferTradeScanToAddPalletToContainer(int Bu_ID, String Pallet_Code, long Account_Container_ID, String Scan) {
        String webMethodName = "op_Transfer_Trade_Scan_To_Add_Palle_To_Container";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        AddPropertyInfo(propertyInfos, "Bu_ID", Bu_ID);
        AddPropertyInfo(propertyInfos, "Pallet_Code", Pallet_Code);
        AddPropertyInfo(propertyInfos, "Account_Container_ID", Account_Container_ID);
        AddPropertyInfo(propertyInfos, "Scan", Scan);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        if (envelope != null) {
            if (envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
                result.setResult(false);
                return result;
            } else {
                SoapObject obj = (SoapObject) envelope.bodyIn;
                WsResult ws_result = Get_WS_Result(obj);
                return ws_result;
            }
        }

        return null;
    }

    // created by code-x John
    // start: 2026-05-01 16:44:08 CST
    // end: 2026-05-01 16:44:08 CST
    public static WsResult opPartReturnInnerOrgForMalaysia(int Bu_ID, long DIII_ID, String qty, String remark,int hrID) {
        String webMethodName = "op_Part_Return_Inner_Org_For_Malaysia";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        AddPropertyInfo(propertyInfos, "Bu_ID", Bu_ID);
        AddPropertyInfo(propertyInfos, "DIII_ID", DIII_ID);
        AddPropertyInfo(propertyInfos, "Qty", qty);
        AddPropertyInfo(propertyInfos, "Remark", remark);
//        AddPropertyInfo(propertyInfos, "ScanX", ScanX);
        AddPropertyInfo(propertyInfos, "HR_ID", hrID);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        if (envelope != null) {
            if (envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
                result.setResult(false);
                return result;
            } else {
                SoapObject obj = (SoapObject) envelope.bodyIn;
                WsResult ws_result = Get_WS_Result(obj);
                return ws_result;
            }
        }

        return null;
    }

    // created by code-x John
    // start: 2026-05-02 13:06:18 CST
    // end: 2026-05-02 13:06:18 CST
    public static WsResult opCheckTradeShipmentLabel(String scanCode) {
        String webMethodName = "op_Check_Trade_Shipment_Label";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        AddPropertyInfo(propertyInfos, "Scan_Code", scanCode);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        if (envelope != null) {
            if (envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
                result.setResult(false);
                return result;
            } else {
                SoapObject obj = (SoapObject) envelope.bodyIn;
                return Get_WS_Result(obj);
            }
        }

        return null;
    }

    // created by code-x John
    // start: 2026-05-02 13:06:18 CST
    // end: 2026-05-02 13:06:18 CST
    public static WsResult opCheckTradeContainerLabel(String scanCode) {
        String webMethodName = "op_Check_Trade_Container_Label";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        AddPropertyInfo(propertyInfos, "Scan_Code", scanCode);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        if (envelope != null) {
            if (envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
                result.setResult(false);
                return result;
            } else {
                SoapObject obj = (SoapObject) envelope.bodyIn;
                return Get_WS_Result(obj);
            }
        }

        return null;
    }

    // created by code-x John
    // start: 2026-05-02 13:06:18 CST
    // end: 2026-05-02 13:06:18 CST
    public static WsResult opCheckTradePalletLabel(String scanCode) {
        String webMethodName = "op_Check_Trade_Pallet_Label";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        AddPropertyInfo(propertyInfos, "Scan_Code", scanCode);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        if (envelope != null) {
            if (envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
                result.setResult(false);
                return result;
            } else {
                SoapObject obj = (SoapObject) envelope.bodyIn;
                return Get_WS_Result(obj);
            }
        }

        return null;
    }

    // created by code-x John
    // start: 2026-05-02 13:06:18 CST
    // end: 2026-05-02 13:06:18 CST
    public static WsResult opTradeLabelAttachShipmentContainer(int hrId, String hrName, String shipmentScan, String containerScan) {
        String webMethodName = "op_Trade_Label_Attach_Shipment_Container";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        AddPropertyInfo(propertyInfos, "HR_ID", hrId);
        AddPropertyInfo(propertyInfos, "HR_Name", hrName);
        AddPropertyInfo(propertyInfos, "ShipmentScan", shipmentScan);
        AddPropertyInfo(propertyInfos, "ContainerScan", containerScan);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        if (envelope != null) {
            if (envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
                result.setResult(false);
                return result;
            } else {
                SoapObject obj = (SoapObject) envelope.bodyIn;
                return Get_WS_Result(obj);
            }
        }

        return null;
    }

    // created by code-x John
    // start: 2026-05-02 13:06:18 CST
    // end: 2026-05-02 13:06:18 CST
    public static WsResult opTradeLabelDetachShipmentContainer(int hrId, String hrName, String shipmentScan, String containerScan) {
        String webMethodName = "op_Trade_Label_Detach_Shipment_Container";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        AddPropertyInfo(propertyInfos, "HR_ID", hrId);
        AddPropertyInfo(propertyInfos, "HR_Name", hrName);
        AddPropertyInfo(propertyInfos, "ShipmentScan", shipmentScan);
        AddPropertyInfo(propertyInfos, "ContainerScan", containerScan);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        if (envelope != null) {
            if (envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
                result.setResult(false);
                return result;
            } else {
                SoapObject obj = (SoapObject) envelope.bodyIn;
                return Get_WS_Result(obj);
            }
        }

        return null;
    }

    // created by code-x John
    // start: 2026-05-02 13:06:18 CST
    // end: 2026-05-02 13:06:18 CST
    public static WsResult opTradeLabelAttachContainerPallet(int hrId, String hrName, String containerScan, String palletScan) {
        String webMethodName = "op_Trade_Label_Attach_Container_Pallet";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        AddPropertyInfo(propertyInfos, "HR_ID", hrId);
        AddPropertyInfo(propertyInfos, "HR_Name", hrName);
        AddPropertyInfo(propertyInfos, "ContainerScan", containerScan);
        AddPropertyInfo(propertyInfos, "PalletScan", palletScan);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        if (envelope != null) {
            if (envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
                result.setResult(false);
                return result;
            } else {
                SoapObject obj = (SoapObject) envelope.bodyIn;
                return Get_WS_Result(obj);
            }
        }

        return null;
    }

    // created by code-x John
    // start: 2026-05-02 13:06:18 CST
    // end: 2026-05-02 13:06:18 CST
    public static WsResult opTradeLabelDetachContainerPallet(int hrId, String hrName, String containerScan, String palletScan) {
        String webMethodName = "op_Trade_Label_Detach_Container_Pallet";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        AddPropertyInfo(propertyInfos, "HR_ID", hrId);
        AddPropertyInfo(propertyInfos, "HR_Name", hrName);
        AddPropertyInfo(propertyInfos, "ContainerScan", containerScan);
        AddPropertyInfo(propertyInfos, "PalletScan", palletScan);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        if (envelope != null) {
            if (envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
                result.setResult(false);
                return result;
            } else {
                SoapObject obj = (SoapObject) envelope.bodyIn;
                return Get_WS_Result(obj);
            }
        }

        return null;
    }

    // created by code-x John
    // start: 2026-05-02 13:06:18 CST
    // end: 2026-05-02 13:06:18 CST
    public static WsResult opTradeLabelAddPalletItem(int hrId, String hrName, String palletScan, String itemScan) {
        String webMethodName = "op_Trade_Label_Add_Pallet_Item";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        AddPropertyInfo(propertyInfos, "HR_ID", hrId);
        AddPropertyInfo(propertyInfos, "HR_Name", hrName);
        AddPropertyInfo(propertyInfos, "PalletScan", palletScan);
        AddPropertyInfo(propertyInfos, "ItemScan", itemScan);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        if (envelope != null) {
            if (envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
                result.setResult(false);
                return result;
            } else {
                SoapObject obj = (SoapObject) envelope.bodyIn;
                return Get_WS_Result(obj);
            }
        }

        return null;
    }

    // created by code-x John
    // start: 2026-05-21 10:22:18 CST
    // end: 2026-05-21 10:22:18 CST
    public static WsResult opTradePalletScanItem(int hrId, String hrName, String itemScan) {
        String webMethodName = "op_Trade_Pallet_Scan_Item";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        AddPropertyInfo(propertyInfos, "HR_ID", hrId);
        AddPropertyInfo(propertyInfos, "HR_Name", hrName);
        AddPropertyInfo(propertyInfos, "ItemScan", itemScan);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        if (envelope != null) {
            if (envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
                result.setResult(false);
                return result;
            } else {
                SoapObject obj = (SoapObject) envelope.bodyIn;
                return Get_WS_Result(obj);
            }
        }

        return null;
    }

    // created by code-x John
    // start: 2026-05-21 10:22:18 CST
    // end: 2026-05-21 10:22:18 CST
    public static WsResult opTradePalletAddScanBox(int hrId, String hrName, String palletScan, String scanBoxJson) {
        String webMethodName = "op_Trade_Pallet_Add_ScanBox";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        AddPropertyInfo(propertyInfos, "HR_ID", hrId);
        AddPropertyInfo(propertyInfos, "HR_Name", hrName);
        AddPropertyInfo(propertyInfos, "PalletScan", palletScan);
        AddPropertyInfo(propertyInfos, "ScanBoxJson", scanBoxJson);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        if (envelope != null) {
            if (envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
                result.setResult(false);
                return result;
            } else {
                SoapObject obj = (SoapObject) envelope.bodyIn;
                return Get_WS_Result(obj);
            }
        }

        return null;
    }

    // created by code-x John
    // start: 2026-05-02 13:06:18 CST
    // end: 2026-05-02 13:06:18 CST
    public static WsResult opTradeLabelRemovePalletItem(int hrId, String hrName, String palletScan, String itemScan) {
        String webMethodName = "op_Trade_Label_Remove_Pallet_Item";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        AddPropertyInfo(propertyInfos, "HR_ID", hrId);
        AddPropertyInfo(propertyInfos, "HR_Name", hrName);
        AddPropertyInfo(propertyInfos, "PalletScan", palletScan);
        AddPropertyInfo(propertyInfos, "ItemScan", itemScan);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        if (envelope != null) {
            if (envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
                result.setResult(false);
                return result;
            } else {
                SoapObject obj = (SoapObject) envelope.bodyIn;
                return Get_WS_Result(obj);
            }
        }

        return null;
    }

    // created by code-x John
    // start: 2026-05-11 10:16:08 CST
    // end: 2026-05-11 10:16:08 CST
    public static WsResult opTradeLabelCheckPallet(int hrId, String hrName, String palletScan) {
        String webMethodName = "op_Trade_Label_Check_Pallet";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        AddPropertyInfo(propertyInfos, "HR_ID", hrId);
        AddPropertyInfo(propertyInfos, "HR_Name", hrName);
        AddPropertyInfo(propertyInfos, "PalletScan", palletScan);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        if (envelope != null) {
            if (envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
                result.setResult(false);
                return result;
            } else {
                SoapObject obj = (SoapObject) envelope.bodyIn;
                return Get_WS_Result(obj);
            }
        }

        return null;
    }

    // created by code-x John
    // start: 2026-05-11 10:16:08 CST
    // end: 2026-05-11 10:16:08 CST
    public static WsResult opTradeLabelUncheckPallet(int hrId, String hrName, String palletScan) {
        String webMethodName = "op_Trade_Label_Uncheck_Pallet";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        AddPropertyInfo(propertyInfos, "HR_ID", hrId);
        AddPropertyInfo(propertyInfos, "HR_Name", hrName);
        AddPropertyInfo(propertyInfos, "PalletScan", palletScan);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        if (envelope != null) {
            if (envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
                result.setResult(false);
                return result;
            } else {
                SoapObject obj = (SoapObject) envelope.bodyIn;
                return Get_WS_Result(obj);
            }
        }

        return null;
    }

    // created by code-x John
    // start: 2026-05-06 15:12:18 CST
    // end: 2026-05-06 15:12:18 CST
    public static WsResult opCheckLogisticsSupplierManifestBarcode(String scanCode) {
        String webMethodName = "op_Check_Logistics_Supplier_Manifest_Barcode";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        AddPropertyInfo(propertyInfos, "Scan_Code", scanCode);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        if (envelope != null) {
            if (envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
                result.setResult(false);
                return result;
            } else {
                SoapObject obj = (SoapObject) envelope.bodyIn;
                return Get_WS_Result(obj);
            }
        }

        return null;
    }

    // created by code-x John
    // start: 2026-05-06 15:12:18 CST
    // end: 2026-05-06 15:12:18 CST
    public static WsResult opLogisAcceptSupplierManifest(long DSIM_ID, int HR_ID, String HR_Name) {
        String webMethodName = "op_Logis_Accept_Supplier_Manifest";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        AddPropertyInfo(propertyInfos, "DSIM_ID", DSIM_ID);
        AddPropertyInfo(propertyInfos, "HR_ID", HR_ID);
        AddPropertyInfo(propertyInfos, "HR_Name", HR_Name);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        if (envelope != null) {
            if (envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
                result.setResult(false);
                return result;
            } else {
                SoapObject obj = (SoapObject) envelope.bodyIn;
                return Get_WS_Result(obj);
            }
        }

        return null;
    }

    // created by code-x John
    // start: 2026-05-06 15:12:18 CST
    // end: 2026-05-06 15:12:18 CST
    public static WsResult opCheckLogisticsAreaManifestBarcode(String scanCode) {
        String webMethodName = "op_Check_Logistics_Area_Manifest_Barcode";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        AddPropertyInfo(propertyInfos, "Scan_Code", scanCode);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        if (envelope != null) {
            if (envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
                result.setResult(false);
                return result;
            } else {
                SoapObject obj = (SoapObject) envelope.bodyIn;
                return Get_WS_Result(obj);
            }
        }

        return null;
    }

    // created by code-x John
    // start: 2026-05-06 15:12:18 CST
    // end: 2026-05-06 15:12:18 CST
    public static WsResult opCheckLogisticsAreaDiiiBarcode(String scanCode) {
        String webMethodName = "op_Check_Logistics_Area_DIII_Barcode";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        AddPropertyInfo(propertyInfos, "Scan_Code", scanCode);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        if (envelope != null) {
            if (envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
                result.setResult(false);
                return result;
            } else {
                SoapObject obj = (SoapObject) envelope.bodyIn;
                return Get_WS_Result(obj);
            }
        }

        return null;
    }

    // created by code-x John
    // start: 2026-05-06 15:12:18 CST
    // end: 2026-05-06 15:12:18 CST
    public static WsResult opCheckLogisticsAreaLocationBarcode(String scanCode) {
        String webMethodName = "op_Check_Logistics_Area_Location_Barcode";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        AddPropertyInfo(propertyInfos, "Scan_Code", scanCode);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        if (envelope != null) {
            if (envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
                result.setResult(false);
                return result;
            } else {
                SoapObject obj = (SoapObject) envelope.bodyIn;
                return Get_WS_Result(obj);
            }
        }

        return null;
    }

    // created by code-x John
    // start: 2026-05-06 15:12:18 CST
    // end: 2026-05-06 15:12:18 CST
    public static WsResult opUpdateLogisticsAreaManifestLocation(long DSIM_ID, long Ist_ID, long Sub_Ist_ID) {
        String webMethodName = "op_Update_Logistics_Area_Manifest_Location";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        AddPropertyInfo(propertyInfos, "DSIM_ID", DSIM_ID);
        AddPropertyInfo(propertyInfos, "Ist_ID", Ist_ID);
        AddPropertyInfo(propertyInfos, "Sub_Ist_ID", Sub_Ist_ID);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        if (envelope != null) {
            if (envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
                result.setResult(false);
                return result;
            } else {
                SoapObject obj = (SoapObject) envelope.bodyIn;
                return Get_WS_Result(obj);
            }
        }

        return null;
    }

    // created by code-x John
    // start: 2026-05-06 15:12:18 CST
    // end: 2026-05-06 15:12:18 CST
    public static WsResult opUpdateLogisticsAreaDiiiLocation(long DIII_ID, long Ist_ID, long Sub_Ist_ID) {
        String webMethodName = "op_Update_Logistics_Area_DIII_Location";
        ArrayList<PropertyInfo> propertyInfos = new ArrayList<>();

        AddPropertyInfo(propertyInfos, "DIII_ID", DIII_ID);
        AddPropertyInfo(propertyInfos, "Ist_ID", Ist_ID);
        AddPropertyInfo(propertyInfos, "Sub_Ist_ID", Sub_Ist_ID);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfos, webMethodName);
        if (envelope != null) {
            if (envelope.bodyIn instanceof SoapFault) {
                WsResult result = new WsResult();
                result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
                result.setResult(false);
                return result;
            } else {
                SoapObject obj = (SoapObject) envelope.bodyIn;
                return Get_WS_Result(obj);
            }
        }

        return null;
    }

    public static WsResult op_Check_Container(String code) {
        return null;
    }

    public static WsResult op_Submit_Delivery(String objectToJson) {
        return null;
    }

    public static WsResult op_Undo_Scan(String code, String type) {
        return null;
    }

    public static List<ProductFeeRdmBean> getProductFeeRdm(int HR_ID, int Bu_ID) {
        String webMethodName = "Get_Product_Fee_RDM";
        ArrayList<PropertyInfo> propertyInfoList = new ArrayList<>();
        AddPropertyInfo(propertyInfoList, "HR_ID", HR_ID);
        AddPropertyInfo(propertyInfoList, "Bu_ID", Bu_ID);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfoList, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;
        WsResult wsResult = Get_WS_Result(obj);

        if (wsResult != null && wsResult.getResult()) {
            String json = wsResult.getErrorInfo();
            Type type = new TypeToken<List<ProductFeeRdmBean>>() {}.getType();
            return JsonUtil.parseJsonToObject(json, type);
        }
        return null;
    }

    public static WsResult judgePartRdmOperationCorrect(int HR_ID, int Bu_ID, int Ac_Title_ID, int Ac_Entity, String Fi_Product_Item, String Fi_Product_Sub_Item) {
        String webMethodName = "Judge_Part_RDM_Operation_Correct";
        ArrayList<PropertyInfo> propertyInfoList = new ArrayList<>();
        AddPropertyInfo(propertyInfoList, "HR_ID", HR_ID);
        AddPropertyInfo(propertyInfoList, "Bu_ID", Bu_ID);
        AddPropertyInfo(propertyInfoList, "Ac_Title_ID", Ac_Title_ID);
        AddPropertyInfo(propertyInfoList, "Ac_Entity", Ac_Entity);
        AddPropertyInfo(propertyInfoList, "Fi_Product_Item", Fi_Product_Item);
        AddPropertyInfo(propertyInfoList, "Fi_Product_Sub_Item", Fi_Product_Sub_Item);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfoList, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;
        WsResult wsResult = Get_WS_Result(obj);
        return wsResult;
    }

    public static WsResult judgeProductRdmOperationCorrect(int HR_ID, int Bu_ID, int Ac_Title_ID, int Ac_Entity, String Fi_Product_Item, String Fi_Product_Sub_Item) {
        String webMethodName = "Judge_Product_RDM_Operation_Correct";
        ArrayList<PropertyInfo> propertyInfoList = new ArrayList<>();
        AddPropertyInfo(propertyInfoList, "HR_ID", HR_ID);
        AddPropertyInfo(propertyInfoList, "Bu_ID", Bu_ID);
        AddPropertyInfo(propertyInfoList, "Ac_Title_ID", Ac_Title_ID);
        AddPropertyInfo(propertyInfoList, "Ac_Entity", Ac_Entity);
        AddPropertyInfo(propertyInfoList, "Fi_Product_Item", Fi_Product_Item);
        AddPropertyInfo(propertyInfoList, "Fi_Product_Sub_Item", Fi_Product_Sub_Item);

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfoList, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;
        WsResult wsResult = Get_WS_Result(obj);
        return wsResult;
    }

    // ===================== 成品发货 (DP Ship Work) =====================

    /**
     * codex by john 2026-11-19 - 新版成品标签短链接服务端解析
     */
    public static WsResult op_Product_New_Code_Pase_Pallet(int Bu_ID, int HR_ID,
                                                           String ScanCode) {
        String webMethodName = "op_Product_New_Code_Pase_Pallet";
        ArrayList<PropertyInfo> propertyInfoList = new ArrayList<>();
        AddPropertyInfo(propertyInfoList, "Bu_ID", Bu_ID);
        AddPropertyInfo(propertyInfoList, "HR_ID", HR_ID);
        AddPropertyInfo(propertyInfoList, "ScanCode", ScanCode == null ? "" : ScanCode);
        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfoList, webMethodName);
        return parseWebAnswer(envelope);
    }

    /**
     * codex by john 2026-11-13 - 成品发货 Android 统一查询入口
     */
    public static WsResult opAndroidDpShipWorkQuery(int HR_ID, int Bu_ID,
                                                    String QueryType, String QueryJson) {
        String webMethodName = "op_Android_DP_ShipWork_Query";
        ArrayList<PropertyInfo> propertyInfoList = new ArrayList<>();
        AddPropertyInfo(propertyInfoList, "HR_ID", HR_ID);
        AddPropertyInfo(propertyInfoList, "Bu_ID", Bu_ID);
        AddPropertyInfo(propertyInfoList, "QueryType", QueryType == null ? "" : QueryType);
        AddPropertyInfo(propertyInfoList, "QueryJson", QueryJson == null ? "{}" : QueryJson);
        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfoList, webMethodName);
        return parseWebAnswer(envelope);
    }

    /**
     * codex by john 2026-11-13 - 成品发货 Android 统一动作入口
     */
    public static WsResult opAndroidDpShipWorkAction(int HR_ID, int Bu_ID,
                                                     String ActionType, String ActionJson) {
        String webMethodName = "op_Android_DP_ShipWork_Action";
        ArrayList<PropertyInfo> propertyInfoList = new ArrayList<>();
        AddPropertyInfo(propertyInfoList, "HR_ID", HR_ID);
        AddPropertyInfo(propertyInfoList, "Bu_ID", Bu_ID);
        AddPropertyInfo(propertyInfoList, "ActionType", ActionType == null ? "" : ActionType);
        AddPropertyInfo(propertyInfoList, "ActionJson", ActionJson == null ? "{}" : ActionJson);
        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfoList, webMethodName);
        return parseWebAnswer(envelope);
    }

    public static WsResult opDpShipWorkListOrders(int Bu_ID) {
        String webMethodName = "op_DP_ShipWork_ListOrders";
        ArrayList<PropertyInfo> propertyInfoList = new ArrayList<>();
        AddPropertyInfo(propertyInfoList, "Bu_ID", Bu_ID);
        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfoList, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;
        return Get_WS_Result(obj);
    }

    public static WsResult opDpShipWorkListPallets(long Work_ID, int Bu_ID) {
        String webMethodName = "op_DP_ShipWork_ListPallets";
        ArrayList<PropertyInfo> propertyInfoList = new ArrayList<>();
        AddPropertyInfo(propertyInfoList, "Work_ID", Work_ID);
        AddPropertyInfo(propertyInfoList, "Bu_ID", Bu_ID);
        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfoList, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;
        return Get_WS_Result(obj);
    }

    public static WsResult opDpShipWorkListLines(long DO_ID, int Bu_ID) {
        String webMethodName = "op_DP_ShipWork_ListLines";
        ArrayList<PropertyInfo> propertyInfoList = new ArrayList<>();
        AddPropertyInfo(propertyInfoList, "DO_ID", DO_ID);
        AddPropertyInfo(propertyInfoList, "Bu_ID", Bu_ID);
        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfoList, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;
        return Get_WS_Result(obj);
    }

    public static WsResult opDpShipWorkListActive(int Bu_ID) {
        String webMethodName = "op_DP_ShipWork_ListActive";
        ArrayList<PropertyInfo> propertyInfoList = new ArrayList<>();
        AddPropertyInfo(propertyInfoList, "Bu_ID", Bu_ID);
        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfoList, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;
        return Get_WS_Result(obj);
    }

    public static List<ShipWorkActiveBean> getShipWorkActiveList() {
        WsResult result = opDpShipWorkListActive(UserSingleton.get().getUserInfo().getBu_ID());
        if (result == null || !result.getResult()) {
            return null;
        }
        String json = result.getInfo();
        if (json == null || json.isEmpty() || "null".equalsIgnoreCase(json)) {
            return null;
        }
        Type type = new TypeToken<List<ShipWorkActiveBean>>() {}.getType();
        return JsonUtil.parseJsonToObject(json, type);
    }

    public static List<ShipWorkOrderBean> getShipWorkOrderList() {
        WsResult result = opDpShipWorkListOrders(UserSingleton.get().getUserInfo().getBu_ID());
        if (result == null || !result.getResult()) {
            return null;
        }
        String json = result.getInfo();
        if (json == null || json.isEmpty() || "null".equalsIgnoreCase(json)) {
            return null;
        }
        Type type = new TypeToken<List<ShipWorkOrderBean>>() {}.getType();
        return JsonUtil.parseJsonToObject(json, type);
    }

    public static List<ShipWorkLineBean> getShipWorkLineList(long DO_ID) {
        WsResult result = opDpShipWorkListLines(DO_ID, UserSingleton.get().getUserInfo().getBu_ID());
        if (result == null || !result.getResult()) {
            return null;
        }
        String json = result.getInfo();
        if (json == null || json.isEmpty() || "null".equalsIgnoreCase(json)) {
            return null;
        }
        Type type = new TypeToken<List<ShipWorkLineBean>>() {}.getType();
        return JsonUtil.parseJsonToObject(json, type);
    }

    public static List<ShipWorkPalletBean> getShipWorkPalletList(long Work_ID) {
        WsResult result = opDpShipWorkListPallets(Work_ID, UserSingleton.get().getUserInfo().getBu_ID());
        if (result == null || !result.getResult()) {
            return null;
        }
        String json = result.getInfo();
        if (json == null || json.isEmpty() || "null".equalsIgnoreCase(json)) {
            return null;
        }
        Type type = new TypeToken<List<ShipWorkPalletBean>>() {}.getType();
        return JsonUtil.parseJsonToObject(json, type);
    }

    public static List<ShipWorkStageAreaBean> getShipWorkStageAreaList(long Warehouse_ID, int Bu_ID) {
        WsResult result = opDpShipWorkListStageAreas(Warehouse_ID, Bu_ID);
        if (result == null || !result.getResult()) {
            return null;
        }
        String json = result.getInfo();
        if (json == null || json.isEmpty() || "null".equalsIgnoreCase(json)) {
            return null;
        }
        Type type = new TypeToken<List<ShipWorkStageAreaBean>>() {}.getType();
        return JsonUtil.parseJsonToObject(json, type);
    }

    public static WsResult opDpShipWorkListStageAreas(long Warehouse_ID, int Bu_ID) {
        String webMethodName = "op_DP_ShipWork_ListStageAreas";
        ArrayList<PropertyInfo> propertyInfoList = new ArrayList<>();
        AddPropertyInfo(propertyInfoList, "Warehouse_ID", Warehouse_ID);
        AddPropertyInfo(propertyInfoList, "Bu_ID", Bu_ID);
        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfoList, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;
        return Get_WS_Result(obj);
    }

    public static WsResult opDpShipWorkConfigureStageArea(long Warehouse_ID, int Bu_ID, long IST_ID, int Operator_ID) {
        String webMethodName = "op_DP_ShipWork_ConfigureStageArea";
        ArrayList<PropertyInfo> propertyInfoList = new ArrayList<>();
        AddPropertyInfo(propertyInfoList, "Warehouse_ID", Warehouse_ID);
        AddPropertyInfo(propertyInfoList, "Bu_ID", Bu_ID);
        AddPropertyInfo(propertyInfoList, "IST_ID", IST_ID);
        AddPropertyInfo(propertyInfoList, "Operator_ID", Operator_ID);
        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfoList, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;
        return Get_WS_Result(obj);
    }

    public static WsResult opDpShipWorkCreate(long DO_ID, long Delivery_ID, long Warehouse_ID, long Stage_Area_ID, int Operator_ID, int Bu_ID) {
        String webMethodName = "op_DP_ShipWork_Create";
        ArrayList<PropertyInfo> propertyInfoList = new ArrayList<>();
        AddPropertyInfo(propertyInfoList, "DO_ID", DO_ID);
        AddPropertyInfo(propertyInfoList, "Delivery_ID", Delivery_ID);
        AddPropertyInfo(propertyInfoList, "Warehouse_ID", Warehouse_ID);
        AddPropertyInfo(propertyInfoList, "Stage_Area_ID", Stage_Area_ID);
        AddPropertyInfo(propertyInfoList, "Operator_ID", Operator_ID);
        AddPropertyInfo(propertyInfoList, "Bu_ID", Bu_ID);
        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfoList, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;
        return Get_WS_Result(obj);
    }

    public static WsResult opDpShipWorkLockFIFO(long Work_ID, long DPI_ID, double Quantity, int Operator_ID, int Bu_ID) {
        String webMethodName = "op_DP_ShipWork_LockFIFO";
        ArrayList<PropertyInfo> propertyInfoList = new ArrayList<>();
        AddPropertyInfo(propertyInfoList, "Work_ID", Work_ID);
        AddPropertyInfo(propertyInfoList, "DPI_ID", DPI_ID);
        AddPropertyInfo(propertyInfoList, "Quantity", Quantity);
        AddPropertyInfo(propertyInfoList, "Operator_ID", Operator_ID);
        AddPropertyInfo(propertyInfoList, "Bu_ID", Bu_ID);
        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfoList, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;
        return Get_WS_Result(obj);
    }

    public static WsResult opDpShipWorkScan(long Work_ID, String Barcode, boolean Ship_Scan, int Operator_ID, int Bu_ID) {
        String webMethodName = "op_DP_ShipWork_Scan";
        ArrayList<PropertyInfo> propertyInfoList = new ArrayList<>();
        AddPropertyInfo(propertyInfoList, "Work_ID", Work_ID);
        AddPropertyInfo(propertyInfoList, "Barcode", Barcode);
        AddPropertyInfo(propertyInfoList, "Ship_Scan", Ship_Scan);
        AddPropertyInfo(propertyInfoList, "Operator_ID", Operator_ID);
        AddPropertyInfo(propertyInfoList, "Bu_ID", Bu_ID);
        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfoList, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;
        return Get_WS_Result(obj);
    }

    public static WsResult opDpShipWorkMoveToStage(long Work_ID, int Operator_ID, int Bu_ID) {
        String webMethodName = "op_DP_ShipWork_MoveToStage";
        ArrayList<PropertyInfo> propertyInfoList = new ArrayList<>();
        AddPropertyInfo(propertyInfoList, "Work_ID", Work_ID);
        AddPropertyInfo(propertyInfoList, "Operator_ID", Operator_ID);
        AddPropertyInfo(propertyInfoList, "Bu_ID", Bu_ID);
        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfoList, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;
        return Get_WS_Result(obj);
    }

    public static WsResult opDpShipWorkReturn(long Work_ID, String Barcode, int Operator_ID, int Bu_ID) {
        String webMethodName = "op_DP_ShipWork_Return";
        ArrayList<PropertyInfo> propertyInfoList = new ArrayList<>();
        AddPropertyInfo(propertyInfoList, "Work_ID", Work_ID);
        AddPropertyInfo(propertyInfoList, "Barcode", Barcode);
        AddPropertyInfo(propertyInfoList, "Operator_ID", Operator_ID);
        AddPropertyInfo(propertyInfoList, "Bu_ID", Bu_ID);
        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfoList, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;
        return Get_WS_Result(obj);
    }

    public static WsResult opDpShipWorkOQC(long Work_ID, long Work_Pallet_ID, boolean Passed, String Remark, int Operator_ID, int Bu_ID) {
        String webMethodName = "op_DP_ShipWork_OQC";
        ArrayList<PropertyInfo> propertyInfoList = new ArrayList<>();
        AddPropertyInfo(propertyInfoList, "Work_ID", Work_ID);
        AddPropertyInfo(propertyInfoList, "Work_Pallet_ID", Work_Pallet_ID);
        AddPropertyInfo(propertyInfoList, "Passed", Passed);
        AddPropertyInfo(propertyInfoList, "Remark", Remark);
        AddPropertyInfo(propertyInfoList, "Operator_ID", Operator_ID);
        AddPropertyInfo(propertyInfoList, "Bu_ID", Bu_ID);
        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfoList, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;
        return Get_WS_Result(obj);
    }

    public static WsResult opDpShipWorkPost(long Work_ID, int Operator_ID, String SheetNo, int Bu_ID) {
        String webMethodName = "op_DP_ShipWork_Post";
        ArrayList<PropertyInfo> propertyInfoList = new ArrayList<>();
        AddPropertyInfo(propertyInfoList, "Work_ID", Work_ID);
        AddPropertyInfo(propertyInfoList, "Operator_ID", Operator_ID);
        AddPropertyInfo(propertyInfoList, "SheetNo", SheetNo);
        AddPropertyInfo(propertyInfoList, "Bu_ID", Bu_ID);
        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfoList, webMethodName);
        SoapObject obj = (SoapObject) envelope.bodyIn;
        return Get_WS_Result(obj);
    }

    public static WsResult opH5DpShipWorkQuery(String queryJson) {
        return callH5DpShipWork("op_H5_DP_ShipWork_Query", queryJson);
    }

    public static WsResult opH5DpShipWorkAction(String actionJson) {
        return callH5DpShipWork("op_H5_DP_ShipWork_Action", actionJson);
    }

    private static WsResult callH5DpShipWork(String webMethodName, String queryJson) {
        ArrayList<PropertyInfo> propertyInfoList = new ArrayList<>();
        AddPropertyInfo(propertyInfoList, "QueryJson", queryJson);
        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfoList, webMethodName);
        if (envelope == null || envelope.bodyIn == null) {
            WsResult result = new WsResult();
            result.setResult(false);
            result.setErrorInfo("网络请求失败");
            return result;
        }
        if (envelope.bodyIn instanceof SoapFault) {
            WsResult result = new WsResult();
            result.setResult(false);
            result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
            return result;
        }
        return Get_WS_Result((SoapObject) envelope.bodyIn);
    }

    /**
     * codex by john 2026-11-12 - 无 CDN 升级检查 V2
     */
    public static WsResult checkMobileUpgradeV2(String accountNo, String deviceId,
                                                String phoneModel, String osVersion,
                                                long currentVersionCode, String currentVersionName,
                                                String networkType) {
        String webMethodName = "CheckMobileUpgradeV2";
        ArrayList<PropertyInfo> propertyInfoList = new ArrayList<>();
        AddPropertyInfo(propertyInfoList, "accountNo", safeValue(accountNo));
        AddPropertyInfo(propertyInfoList, "deviceId", safeValue(deviceId));
        AddPropertyInfo(propertyInfoList, "phoneModel", safeValue(phoneModel));
        AddPropertyInfo(propertyInfoList, "osVersion", safeValue(osVersion));
        AddPropertyInfo(propertyInfoList, "currentVersionCode", currentVersionCode);
        AddPropertyInfo(propertyInfoList, "currentVersionName", safeValue(currentVersionName));
        AddPropertyInfo(propertyInfoList, "networkType", safeValue(networkType));

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfoList, webMethodName);
        return parseWebAnswer(envelope);
    }

    /**
     * codex by john 2026-11-12 - 无 CDN 升级事件上报 V2
     */
    public static WsResult reportMobileUpgradeEventV2(String sessionId, long versionCode,
                                                       String eventType, String message) {
        String webMethodName = "ReportMobileUpgradeEventV2";
        ArrayList<PropertyInfo> propertyInfoList = new ArrayList<>();
        AddPropertyInfo(propertyInfoList, "sessionId", safeValue(sessionId));
        AddPropertyInfo(propertyInfoList, "versionCode", versionCode);
        AddPropertyInfo(propertyInfoList, "eventType", safeValue(eventType));
        AddPropertyInfo(propertyInfoList, "message", safeValue(message));

        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfoList, webMethodName);
        return parseWebAnswer(envelope);
    }

    private static WsResult parseWebAnswer(SoapSerializationEnvelope envelope) {
        if (envelope == null || envelope.bodyIn == null) {
            WsResult result = new WsResult();
            result.setResult(false);
            result.setErrorInfo("网络请求失败");
            return result;
        }
        if (envelope.bodyIn instanceof SoapFault) {
            WsResult result = new WsResult();
            result.setResult(false);
            result.setErrorInfo(((SoapFault) envelope.bodyIn).faultstring);
            return result;
        }
        return Get_WS_Result((SoapObject) envelope.bodyIn);
    }

    private static String safeValue(String value) {
        return value == null ? "" : value;
    }

    public static WsResult op_Check_DeliveryOrder(String code) {
        return null;
    }

    /**
     * codex by john 2026-11-21 - 冻结小箱批量放行/撤销
     */
    public static WsResult op_MW_Frozen_Small_Box_Issue_Allow_Batch(
            int Bu_ID, long MW_ID, int HR_ID,
            String ScanCodesJson, String ActionType, String Reason) {
        String webMethodName = "op_MW_Frozen_Small_Box_Issue_Allow_Batch";
        ArrayList<PropertyInfo> propertyInfoList = new ArrayList<>();
        AddPropertyInfo(propertyInfoList, "Bu_ID", Bu_ID);
        AddPropertyInfo(propertyInfoList, "MW_ID", MW_ID);
        AddPropertyInfo(propertyInfoList, "HR_ID", HR_ID);
        AddPropertyInfo(propertyInfoList, "ScanCodesJson", safeValue(ScanCodesJson));
        AddPropertyInfo(propertyInfoList, "ActionType", safeValue(ActionType));
        AddPropertyInfo(propertyInfoList, "Reason", safeValue(Reason));
        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfoList, webMethodName);
        return parseWebAnswer(envelope);
    }

    /**
     * codex by john 2026-11-21 - 按人员获取移动端功能按钮
     */
    public static WsResult op_Get_Mobile_Feature_Menu(int HR_ID) {
        String webMethodName = "op_Get_Mobile_Feature_Menu";
        ArrayList<PropertyInfo> propertyInfoList = new ArrayList<>();
        AddPropertyInfo(propertyInfoList, "HR_ID", HR_ID);
        SoapSerializationEnvelope envelope = invokeSupplierWS(propertyInfoList, webMethodName);
        return parseWebAnswer(envelope);
    }

    public static WsResult op_Get_Income_Location_Confirm(int hrId) {
        String methodName = "op_Get_Income_Location_Confirm";
        ArrayList<PropertyInfo> properties = new ArrayList<>();
        AddPropertyInfo(properties, "HR_ID", hrId);
        return parseWebAnswer(invokeSupplierWS(properties, methodName));
    }
}
