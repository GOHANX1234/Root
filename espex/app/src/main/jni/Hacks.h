#ifndef DESI_ESP_IMPORTANT_HACKS_H
#define DESI_ESP_IMPORTANT_HACKS_H

#include "socket.h"

Request request;
Response response;
Options options;
float x,y;
char extra[30];
char mame[60];
int botCount,playerCount;
Color clr,clrHealth;
float nx,ny,nz;


bool isOutsideScreen(const Vec2 & pos, const Vec2 & screen) {
    if (pos.y < 0) {
        return true;
    }
    if (pos.x > screen.x) {
        return true;
    }
    if (pos.y > screen.y) {
        return true;
    }
    return pos.x < 0;
}

Vec2 pushToScreenBorder(const Vec2 &Pos, const Vec2& screen, float offset) {
    float x = Pos.x;
    float y =  Pos.y;
    if (Pos.y < 0) {
        y = -offset;
    }
    if (Pos.x > screen.x) {
        x = screen.x + offset;
    }
    if (Pos.y > screen.y) {
        y = screen.y + offset;
    }
    if (Pos.x < 0) {
        x = -offset;
    }
    return Vec2(x, y);
}
std::string GetItemsID(int wp) {
    if (wp==102) return "Health";
   /* else if (wp == 2)  return "M4A1";
    else if (wp == 80) return "M4A1-LV1";
    else if (wp == 81) return "M4A1-LV2";
    else if (wp == 82) return "M4A1-LV3";
	*/
	else return "Unknown";
}

	


void DrawESP(ESP esp, int screenWidth, int screenHeight) {



   botCount=0;playerCount=0;
   request.ScreenHeight=screenHeight;
   request.ScreenWidth=screenWidth;
   request.Mode = InitMode;
   request.options = options;
   //
   send((void*)&request,sizeof(request));
   receive((void*)&response);
   
   
   botCount = 0;
   playerCount = 0;
   
   
        if(response.Success) {                            
            float textsize=screenHeight/50;
            for (int i = 0; i < response.PlayerCount; i++) {
				
				Vector3 HeadPos = response.Players[i].Head;
				Vector3 RootPos = response.Players[i].Root;
				Vector3 TargetPosHead = response.Players[i].TargetHead;
				Vector3 TargetPosRoot = response.Players[i].TargetRoot;
				Vector3 HeadPos360 = response.Players[i].Head;
				Vector3 RootPos360 = response.Players[i].Root;
				
				int health = response.Players[i].Health;
				float dis = response.Players[i].Distance;
				float BoxHeight = abs(RootPos.Y - HeadPos.Y);
                float BoxWidth = BoxHeight * 0.52f;
				float BoxHTarg = abs(TargetPosRoot.Y - TargetPosHead.Y);
                float BoxWTarg = BoxHTarg * 0.52f;
	         	x = response.Players[i].Head.X;
			    y = response.Players[i].Head.Y;
				float magic_number = (response.Players[i].Distance * response.fov);
			    float mx = (screenWidth / 4) / magic_number;
			    float my = (screenWidth / 1.38) / magic_number;
			    float top = y - my + (screenWidth / 1.7) / magic_number;
				
				
				Color col360 = (response.Players[i].isKnock == 8) ? Color().Red() : Color().White();
col360.a = 128;
				
				Vec2 screen(screenWidth, screenHeight);
int borders = isOutsideScreen(Vec2(HeadPos360.X, HeadPos360.Y), screen);
if (is3600 && borders) {
    // Tính toán vị trí tâm vòng tròn
    Vec2 hintDotRenderPos = pushToScreenBorder(Vec2(HeadPos360.X, HeadPos360.Y), Vec2(screenWidth, screenHeight), -50);
    
    // Thiết lập bán kính và màu sắc
    float radius = 35.0f;
    
    
  
    // Vẽ vòng tròn nền
    esp.DrawFilledCircle(col360, hintDotRenderPos, radius);
    
    // Chuẩn bị văn bản
    std::string strDistance = "[" + std::to_string((int)dis) + "M]";
    float fontSize = 15.0f;

    // Ước lượng kích thước văn bản
    float charWidthFactor = 0.5f; // Hệ số chiều rộng mỗi ký tự (thử nghiệm điều chỉnh)
    float approxTextWidth = strDistance.length() * fontSize * charWidthFactor;
    float approxTextHeight = fontSize; // Ước lượng chiều cao

    // Tính vị trí để văn bản nằm chính giữa vòng tròn
    Vec2 textPos(
        hintDotRenderPos.x - approxTextWidth / 50,
        hintDotRenderPos.y - approxTextHeight / 50
    );
    
    // Vẽ văn bản màu đen
    esp.DrawText(Color().Black(), strDistance.c_str(), textPos, fontSize);
}
		


				
				
				
				
				if (HeadPos.X < 1 || RootPos.X < 1)
			    continue;
     
				
				if (response.Players[i].isBot) {       
                botCount++;            
                } else {
                playerCount++;
                }
				
				
		  
             /*   if(isPlayerLine){
                esp.DrawLine(Color().White(), 1, Vec2(screenWidth / 2, screenHeight / 8), Vec2(x, y));
				}*/
				// Xác định màu đỏ nếu isKnock == 8, ngược lại màu trắng
Color col = (response.Players[i].isKnock == 8) ? Color().Red() : Color().White();

Color colhe = (response.Players[i].isKnock == 8) ? Color().Red() : Color().Green();
				
				
				
				if (lines) {
    esp.DrawLine(col, 1.5f,Vec2(screenWidth / 2, screenHeight / 11.5),Vec2(HeadPos.X, HeadPos.Y));
}

// Vẽ box nếu cần
if (boxe) {
    Vec2 start(HeadPos.X - BoxWidth / 2, HeadPos.Y);
    Vec2 end(start.x + BoxWidth, start.y + BoxHeight);
    esp.DrawRect(col, 1.5f, start, end, 3);
}







if (infos) {
    // Khoảng cách chữ so với đỉnh hộp
    float textOffset = 7;
    // Vẽ chữ lên phía trên hộp: HeadPos.Y – (7)
    Vec2 drawPos(HeadPos.X, HeadPos.Y - textOffset);
    sprintf(extra, "%0.f M", response.Players[i].Distance);
    esp.DrawText(Color(255,180,0), extra, drawPos, 20.0f);
}
			
			/*
			if(infos){
            Vec2 namepos(HeadPos.X, HeadPos.Y - 20.0f + 1.f);
			std::string nameTag = (response.Players[i].isBot > 0 ? " AI " : " PLAYER ");
			//sprintf(mame, "%s", nameTag);
			
      //      esp.DrawText(Color::Silver(), s.c_str(), drawPos, Config.text_size + 0.7f);
            esp.DrawText(Color().White(),nameTag.c_str(), namepos, 20.0f);
		}*/

	if (heal) {
    // 1. Cấu hình kích thước và khoảng cách
    const float healthBarWidth   = 100.0f;      // có thể thay 100.0f bằng BoxWidth nếu muốn theo kích thước hộp
    const float healthBarHeight  = 5.0f;
    const float barBoxGap        = 4.0f;        // khoảng cách giữa đáy box và thanh máu

    // 2. Tính toạ độ tâm, rồi biên của thanh máu
    float centerX = HeadPos.X;  // chạy ngang qua giữa đầu
    float barX    = centerX - healthBarWidth * 0.5f;
    float barY    = HeadPos.Y - barBoxGap - healthBarHeight;

    // 3. Tính tỉ lệ phần trăm và độ rộng thực của thanh máu
    // 1. tính tọa độ, tỉ lệ như trước…
float hpPercent = std::clamp(health / 200.0f, 0.0f, 1.0f);
float hpW       = healthBarWidth * hpPercent;

// 2. build màu
int R = int(255 * (1.0f - hpPercent));
int G = int(255 * hpPercent);
Color bgCol(50, 50, 50, 200);
Color outlineCol(255, 255, 255, 150);
Color hpCol(R, G, 0, 255);

// 3. vẽ nền
esp.DrawFilledRect(bgCol, Vec2(barX, barY), Vec2(barX + healthBarWidth, barY + healthBarHeight), 2.0f);

// 4. vẽ thanh máu
esp.DrawFilledRect(colhe, Vec2(barX, barY), Vec2(barX + hpW,      barY + healthBarHeight), 2.0f);

// 5. vẽ viền
esp.DrawRect(outlineCol, 1.0f, Vec2(barX, barY), Vec2(barX + healthBarWidth, barY + healthBarHeight), 2.0f);
}	
		
		


if(counttt) {
if (botCount + playerCount > 0) {
esp.DrawEnemyCount(Color(180, 0, 0),Vec2(screenWidth / 2 - screenHeight / 9, screenHeight / 16),Vec2(screenWidth / 2 + screenHeight / 9,
screenHeight / 10.5));
sprintf(extra, "%d", playerCount + botCount);
esp.DrawText(Color().White(), extra, Vec2(screenWidth / 2, screenHeight / 11.5),
screenHeight / 40);
} else {
esp.DrawEnemyCount(Color(0, 100, 255),
Vec2(screenWidth / 2 - screenHeight / 9, screenHeight / 16),
Vec2(screenWidth / 2 + screenHeight / 9,
screenHeight / 10.5));
esp.DrawText(Color().White(), "CLEAR",
Vec2(screenWidth / 2, screenHeight / 11.5), screenHeight / 40);
}
}




	
if (isPlayerHealth){
                    int lhealth;  
					if (isHealth1)  
					{  
						lhealth = 13;  
					}  
					else if (isHealth2)  
					{  
						lhealth = 30;  
					}  
					float healthLength = screenHeight / lhealth;  

					if (healthLength < mx)  
						healthLength = mx;  
						  
					if (response.Players[i].Health < 25)  
                        if (isHealth1) {  
						clrHealth = Color(255, 0, 0, 150);  
                        } else {  
                        clrHealth = Color(255, 0, 0);  
                        }  
                          
					else if (response.Players[i].Health < 50)  
                        if (isHealth1) {  
						clrHealth = Color(255, 165, 0, 150);  
                        }else{  
                        clrHealth = Color(255, 165, 0);  
                        }  
						  
					else if (response.Players[i].Health < 75)  
                        if (isHealth1) {  
						clrHealth = Color(255, 255, 0, 150);  
                        } else {  
                        clrHealth = Color(255, 255, 0);  
                        }			  
					else  
						if (isHealth1) {  
						clrHealth = Color().Green();  
                        } else {  
                        clrHealth = Color(0, 255, 0);  
                        }  
					

                 if (isHealth1) {  
				 float offsetY = screenHeight / 67; // Có thể điều chỉnh mẫu số để thay đổi độ cao

                esp.DrawFilledRect(clrHealth,Vec2(x - healthLength, top - screenHeight / 30 - screenHeight / 67),Vec2(x - healthLength + (2 * healthLength) * response.Players[i].Health / 200, top - screenHeight / 110 - screenHeight/67));  
                esp.DrawRect(Color(20,20,20), 1,Vec2(x - healthLength, top - screenHeight / 30 - screenHeight / 67),Vec2(x + healthLength, top - screenHeight / 110 - offsetY));  
            }  
        }

			if(infos){
			std::string nameTag;
			nameTag += "[";
			nameTag += (response.Players[i].isBot > 0 ? "AI" : "PLAYER");
			nameTag += "]";
		    Vec2 namepos(x, top - screenHeight / 35);
			esp.DrawText(Color().White(), nameTag.c_str(),namepos, 20.0f);					
			}
			
			if(weaponn){
			std::string wpTag;			
			wpTag += (response.Players[i].namewp);
		    Vec2 drawPos(HeadPos.X, HeadPos.Y + BoxHeight + 20.0f + 1.f);
			esp.DrawText(Color().White(), wpTag.c_str(),drawPos, 20.0f);					
			}
			
			if (targett) {
    esp.DrawLine(Color().Green(), 1.5f,Vec2(screenWidth / 2, screenHeight / 11.5),Vec2(TargetPosHead.X, TargetPosHead.Y));
    Vec2 start(TargetPosHead.X - BoxWTarg / 2, TargetPosHead.Y);
    Vec2 end(start.x + BoxWTarg, start.y + BoxHTarg);
    esp.DrawRect(Color().Green(), 1.5f, start, end, 3);
}


			
			
			
			
				
           }
        }
                    } //response.ItemsCount



#endif //DESI_IMPORTANT_HACK_H

