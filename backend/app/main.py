from fastapi import FastAPI, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from app.models import CommunityImpactReport, FirmwareUpdateInfo
from app.fota_service import fetch_firmware_report
from app.community_service import fetch_community_impact

app = FastAPI(
    title="GalaxyPulse Backend API",
    version="1.0.0",
    description="Backend para monitoreo FOTA de Samsung Galaxy, changelogs oficiales y análisis comunitario en foros/redes.",
)

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_methods=["*"],
    allow_headers=["*"],
)


@app.get("/health")
async def health():
    return {"status": "ok", "service": "galaxypulse-backend"}


@app.get("/api/v1/updates/{model}/{csc}", response_model=FirmwareUpdateInfo)
async def get_firmware_update(model: str, csc: str):
    try:
        return await fetch_firmware_report(model, csc)
    except Exception as exc:
        raise HTTPException(status_code=502, detail=f"No se pudo consultar FOTA Samsung: {exc}")


@app.get("/api/v1/community/{model}", response_model=CommunityImpactReport)
async def get_community_impact(model: str):
    return await fetch_community_impact(model)
